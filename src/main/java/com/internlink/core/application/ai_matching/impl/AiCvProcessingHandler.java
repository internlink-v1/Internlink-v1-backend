package com.internlink.core.application.ai_matching.impl;

import com.internlink.core.domain.ai_matching.AiRun;
import com.internlink.core.domain.ai_matching.SkillTaxonomy;
import com.internlink.core.domain.ai_matching.StudentSkill;
import com.internlink.core.domain.ai_matching.StudentSkillId;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.system.Document;
import com.internlink.core.infrastructure.integration.ai.AiServiceClient;
import com.internlink.core.infrastructure.persistence.jpa.JpaAiRunRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaDocumentRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaSkillTaxonomyRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaStudentSkillRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;
import com.internlink.core.presentation.ai_matching.dto.response.StudentSkillResponse;
import com.internlink.core.shared.enums.AiRunStatus;
import com.internlink.core.shared.enums.AiRunType;
import com.internlink.core.shared.enums.DocumentType;
import com.internlink.core.shared.enums.SkillSource;
import com.internlink.core.shared.enums.UserRole;
import com.internlink.core.shared.exception.BadRequestException;
import com.internlink.core.shared.exception.ForbiddenException;
import com.internlink.core.shared.exception.ResourceNotFoundException;
import com.internlink.core.shared.security.SecurityGuard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiCvProcessingHandler {

    /** Câu nguồn nói chưa có / đang học kỹ năng → không giữ trạng thái đã xác nhận. */
    private static final Set<String> NOT_YET_HELD = Set.of("negated", "learning");

    private final JpaUserRepository userRepository;
    private final JpaDocumentRepository documentRepository;
    private final JpaAiRunRepository aiRunRepository;
    private final JpaSkillTaxonomyRepository taxonomyRepository;
    private final JpaStudentSkillRepository studentSkillRepository;
    private final AiServiceClient aiServiceClient;
    private final AiMatchingMapper mapper;
    private final SecurityGuard securityGuard;
    private final AiTransactions tx;

    public record CvProcessingResult(AiRun run, List<StudentSkillResponse> skills) {}

    /**
     * Ba bước, không giữ kết nối DB khi chờ AI (M5): (1) kiểm tra quyền/tài liệu trong tx đọc ngắn,
     * (2) gọi AI ngoài transaction, (3) ghi ai_runs + student_skills trong một tx ghi ngắn.
     */
    public CvProcessingResult processCvSkills(UUID studentId, UUID documentId, String cvText,
                                             Map<String, Object> context) {
        return process(studentId, documentId, cvText, context, run -> {});
    }

    private CvProcessingResult process(UUID studentId, UUID documentId, String cvText,
                                       Map<String, Object> context, Consumer<AiRun> afterRunSaved) {
        String documentName = tx.read(() -> {
            loadStudent(studentId);
            if (cvText == null || cvText.isBlank() || cvText.length() > 100000) {
                throw new BadRequestException("Nội dung CV phải có từ 1 đến 100.000 ký tự");
            }
            Document document = loadOwnedCv(studentId, documentId);
            return document == null ? null : document.getOriginalName();
        });

        // 1. Gọi sang AI Microservice để trích xuất kỹ năng (ngoài transaction)
        OffsetDateTime startedAt = OffsetDateTime.now();
        boolean allowCloud = Boolean.TRUE.equals(context.get("allow_cloud"));
        Map<String, Object> aiResult = context.containsKey("document_base64")
            ? aiServiceClient.extractDocument(documentName, (String) context.get("document_base64"), allowCloud)
            : allowCloud ? aiServiceClient.extractSkills(cvText, true) : aiServiceClient.extractSkills(cvText);

        return tx.write(() -> persist(studentId, loadStudent(studentId), loadOwnedCv(studentId, documentId),
            cvText, context, aiResult, startedAt, afterRunSaved));
    }

    private User loadStudent(UUID studentId) {
        return userRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", studentId));
    }

    private Document loadOwnedCv(UUID studentId, UUID documentId) {
        if (documentId == null) return null;
        Document cvDocument = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        if (!cvDocument.getOwner().getId().equals(studentId)
            || cvDocument.getDocumentType() != DocumentType.CV) {
            throw new ForbiddenException("Tài liệu nguồn phải là CV thuộc sở hữu của sinh viên");
        }
        return cvDocument;
    }

    private CvProcessingResult persist(UUID studentId, User student, Document cvDocument, String cvText,
                                       Map<String, Object> context, Map<String, Object> aiResult,
                                       OffsetDateTime startedAt, Consumer<AiRun> afterRunSaved) {
        boolean failed = Set.of("FAILED", "EMPTY_RESPONSE").contains(aiResult.getOrDefault("status", ""));
        Map<String, Object> snapshot = new HashMap<>(context);
        snapshot.remove("document_base64");
        snapshot.put("text_length", cvText.length());

        // 2. Ghi nhật ký chạy AI (ai_runs)
        AiRun run = AiRun.builder()
            .runType(AiRunType.CV_EXTRACTION)
            .student(student)
            .sourceDocument(cvDocument)
            .status(failed ? AiRunStatus.FAILED : AiRunStatus.COMPLETED)
            .modelName(String.valueOf(aiResult.getOrDefault("model", "skills-extraction-transformer")))
            .inputHash(aiResult.get("source_hash") == null ? sha256(cvText) : aiResult.get("source_hash").toString())
            .taxonomyVersion((String) aiResult.get("taxonomy_version"))
            .modelVersion((String) aiResult.get("prompt_version"))
            .inputSnapshot(snapshot)
            .outputResult(aiResult)
            .errorDetail(failed ? Map.of("message", "Dịch vụ AI không trả được kết quả trích xuất. Kiểm tra kết nối và thử lại.") : null)
            .startedAt(startedAt)
            .completedAt(OffsetDateTime.now())
            .build();
        aiRunRepository.save(run);
        afterRunSaved.accept(run);
        if (failed) return new CvProcessingResult(run, List.of());

        // 3. Phân tích kết quả và lưu vào student_skills. Kỹ năng CV_AI đi theo CV vừa phân tích:
        // kỹ năng của CV cũ mà CV mới không còn nêu sẽ bị gỡ; kỹ năng tự khai không bị động tới.
        List<Map<String, Object>> extractedSkills = mapper.extractSkillItems(aiResult);
        List<StudentSkill> skillsToSave = new ArrayList<>();
        Set<String> foundSkillIds = new HashSet<>();

        for (Map<String, Object> item : extractedSkills) {
            String skillId = mapper.getString(item, "skill_id", "id");
            if (skillId == null || foundSkillIds.contains(skillId)) continue;

            Optional<SkillTaxonomy> taxonomyOpt = taxonomyRepository.findById(skillId);
            if (taxonomyOpt.isEmpty()) continue;
            foundSkillIds.add(skillId);

            StudentSkillId id = new StudentSkillId(studentId, skillId);
            Optional<StudentSkill> existing = studentSkillRepository.findById(id);
            if (existing.isPresent() && existing.get().getSource() != SkillSource.CV_AI) {
                continue;
            }
            String assertion = String.valueOf(item.getOrDefault("assertion_status", "unknown"));
            // Kỹ năng đã xác nhận và CV mới vẫn khẳng định có → giữ xác nhận, chỉ cập nhật minh chứng.
            boolean keepConfirmed = existing.isPresent()
                    && Boolean.TRUE.equals(existing.get().getIsConfirmed())
                    && !NOT_YET_HELD.contains(assertion);
            StudentSkill studentSkill = existing.orElse(StudentSkill.builder()
                    .id(id)
                    .student(student)
                    .skill(taxonomyOpt.get())
                    .source(SkillSource.CV_AI)
                    .build());

            Object conf = item.get("confidence");
            if (conf instanceof Number num) {
                studentSkill.setConfidence(BigDecimal.valueOf(num.doubleValue()));
            }

            // HUMAN-IN-THE-LOOP: AI không tự xác nhận. Kỹ năng mới luôn ở trạng thái chờ duyệt;
            // chỉ giữ xác nhận sinh viên đã đặt trước đó khi CV mới vẫn nêu kỹ năng này.
            studentSkill.setIsConfirmed(keepConfirmed);
            studentSkill.setEvidenceDocument(cvDocument);
            Map<String, Object> evidence = new HashMap<>();
            if (run.getId() != null) evidence.put("runId", run.getId().toString());
            evidence.put("sourceHash", run.getInputHash());
            evidence.put("sourceKind", context.containsKey("document_base64") ? "document" : "submitted_text");
            evidence.put("assertionStatus", item.getOrDefault("assertion_status", "unknown"));
            evidence.put("evidence", item.getOrDefault("evidence", Map.of()));
            evidence.put("taxonomyVersion", aiResult.getOrDefault("taxonomy_version", "unknown"));
            studentSkill.setAiEvidence(evidence);

            skillsToSave.add(studentSkill);
        }

        List<StudentSkill> stale = studentSkillRepository.findByIdStudentId(studentId).stream()
            .filter(s -> s.getSource() == SkillSource.CV_AI && !foundSkillIds.contains(s.getId().getSkillId()))
            .toList();
        if (!stale.isEmpty()) studentSkillRepository.deleteAll(stale);

        List<StudentSkill> saved = studentSkillRepository.saveAll(skillsToSave);
        return new CvProcessingResult(run, saved.stream().map(mapper::toStudentSkillResponse).toList());
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public UUID reprocessFailedCvRun(UUID runId, String cvText) {
        securityGuard.requireRole(UserRole.ADMIN);
        UUID[] source = tx.write(() -> {
            AiRun original = lockRetryable(runId);
            return new UUID[] {original.getStudent().getId(),
                original.getSourceDocument() != null ? original.getSourceDocument().getId() : null};
        });
        // Kiểm tra lại và đánh dấu lượt gốc trong CÙNG tx ghi lượt mới: hai admin bấm "xử lý lại"
        // cùng lúc thì người sau bị từ chối và lượt mới của họ không được lưu.
        CvProcessingResult result = process(source[0], source[1], cvText,
            Map.of("retry_of", runId.toString()), run -> {
                AiRun original = lockRetryable(runId);
                Map<String, Object> snapshot = new HashMap<>(original.getInputSnapshot());
                snapshot.put("retry_run_id", String.valueOf(run.getId()));
                original.setInputSnapshot(snapshot);
                aiRunRepository.save(original);
            });
        return result.run().getId();
    }

    private AiRun lockRetryable(UUID runId) {
        AiRun original = aiRunRepository.findForRetryById(runId)
            .orElseThrow(() -> new ResourceNotFoundException("AiRun", "id", runId));
        if (original.getRunType() != AiRunType.CV_EXTRACTION
                || original.getStatus() != AiRunStatus.FAILED || original.getStudent() == null) {
            throw new BadRequestException("Chỉ có thể xử lý lại lượt trích xuất CV bị lỗi có sinh viên nguồn");
        }
        if (original.getInputSnapshot() != null && original.getInputSnapshot().containsKey("retry_run_id")) {
            throw new BadRequestException("Lượt này đã được xử lý lại. Hãy xem lượt xử lý mới nhất");
        }
        return original;
    }
}
