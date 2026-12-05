package com.internlink.core.application.ai_matching.impl;

import com.internlink.core.application.ai_matching.EligibilityResult;
import com.internlink.core.application.ai_matching.RecommendationCandidateService;
import com.internlink.core.application.ai_matching.RecommendationEligibilityService;
import com.internlink.core.domain.recruitment.JobPosition;
import com.internlink.core.domain.recruitment.JobSkill;
import com.internlink.core.domain.student.StudentProfile;
import com.internlink.core.infrastructure.integration.ai.AiEmbeddingResult;
import com.internlink.core.infrastructure.integration.ai.AiServiceClient;
import com.internlink.core.infrastructure.persistence.jpa.*;
import com.internlink.core.presentation.ai_matching.dto.response.AiMatchScoreResponse;
import com.internlink.core.shared.enums.ApplicationMethod;
import com.internlink.core.shared.enums.JobStatus;
import com.internlink.core.shared.enums.RequirementType;
import com.internlink.core.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AiMatchScoringHandler {

    private final JpaJobPositionRepository jobPositionRepository;
    private final JpaJobSkillRepository jobSkillRepository;
    private final JpaStudentSkillRepository studentSkillRepository;
    private final JpaStudentProfileRepository studentProfileRepository;
    private final AiServiceClient aiServiceClient;
    private final EmbeddingPreparationService embeddingPreparationService;
    private final AiMatchingMapper mapper;
    private final RecommendationCandidateService candidateService;
    private final RecommendationEligibilityService eligibilityService;
    private final AiTransactions tx;

    /**
     * M5: chỉ đọc DB trong một tx đọc ngắn, chụp dữ liệu thành JobSnapshot/StudentContext
     * (không còn entity lazy), rồi mới gọi embedding + xếp hạng AI ở ngoài transaction.
     */
    public AiMatchScoreResponse calculateMatchScoreForJob(UUID studentId, UUID jobId) {
        SingleJobInput input = tx.read(() -> {
            JobPosition job = jobPositionRepository.findById(jobId)
                .filter(j -> j.getStatus() == JobStatus.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosition", "id", jobId));
            EligibilityResult eligibility = eligibilityService.evaluateJobEligibility(studentId, job, OffsetDateTime.now());
            return new SingleJobInput(JobSnapshot.of(job, jobSkillRepository.findByIdJobId(jobId)),
                eligibility, studentContext(studentId));
        });
        JobSnapshot job = input.job();
        Map<String, AiEmbeddingResult> embeddings = embeddingPreparationService.prepare(List.of(
            studentDocument(studentId, input.student()), jobDocument(job)));
        Map<String, Object> student = studentPayload(studentId, input.student(), embeddings.get("student"));
        Map<String, Object> jobPayload = jobPayload(job, embeddings.get(job.id().toString()));
        Map<String, Object> result = aiServiceClient.rankJobs(student, List.of(jobPayload)).getFirst();
        return response(job, result, input.eligibility());
    }

    public List<AiMatchScoreResponse> recommendJobsForStudent(UUID studentId, UUID termId) {
        RecommendationInput input = tx.read(() -> {
            List<JobPosition> eligibleJobs = candidateService.findEligibleCandidateJobs(studentId, termId);
            if (eligibleJobs.isEmpty()) return new RecommendationInput(List.of(), null);
            Map<UUID, List<JobSkill>> requirements = jobSkillRepository.findByIdJobIdIn(
                eligibleJobs.stream().map(JobPosition::getId).toList()).stream()
                .collect(Collectors.groupingBy(skill -> skill.getId().getJobId()));
            return new RecommendationInput(eligibleJobs.stream()
                .map(job -> JobSnapshot.of(job, requirements.getOrDefault(job.getId(), List.of())))
                .toList(), studentContext(studentId));
        });
        List<JobSnapshot> eligibleJobs = input.jobs();
        if (eligibleJobs.isEmpty()) return List.of();
        StudentContext context = input.student();
        List<AiMatchScoreResponse> responses = new ArrayList<>();

        for (int offset = 0; offset < eligibleJobs.size(); offset += 100) {
            List<JobSnapshot> batch = eligibleJobs.subList(offset, Math.min(offset + 100, eligibleJobs.size()));
            List<EmbeddingDocument> documents = new ArrayList<>();
            documents.add(studentDocument(studentId, context));
            batch.forEach(job -> documents.add(jobDocument(job)));
            Map<String, AiEmbeddingResult> embeddings = embeddingPreparationService.prepare(documents);
            Map<String, Object> student = studentPayload(studentId, context, embeddings.get("student"));
            List<Map<String, Object>> payload = batch.stream()
                .map(job -> jobPayload(job, embeddings.get(job.id().toString())))
                .toList();
            Map<String, Map<String, Object>> results = aiServiceClient.rankJobs(student, payload).stream()
                .collect(Collectors.toMap(row -> String.valueOf(row.get("job_id")), row -> row));
            for (JobSnapshot job : batch) {
                Map<String, Object> result = results.get(job.id().toString());
                if (result != null) responses.add(response(job, result, EligibilityResult.eligible()));
            }
        }
        responses.sort(Comparator.comparing(AiMatchScoreResponse::getScoreAvailable).reversed()
            .thenComparing(AiMatchScoreResponse::getMatchScore, Comparator.reverseOrder())
            .thenComparing(row -> row.getJobId().toString()));
        return responses;
    }

    private StudentContext studentContext(UUID id) {
        StudentProfile profile = studentProfileRepository.findByUserId(id).orElse(null);
        List<String> skillIds = studentSkillRepository.findByIdStudentIdAndIsConfirmedTrue(id).stream()
            .map(skill -> skill.getSkill().getId()).distinct().toList();
        return new StudentContext(
            profile == null || profile.getBio() == null ? "" : profile.getBio(), skillIds,
            profile == null ? "0" : String.valueOf(profile.getVersion()));
    }

    private EmbeddingDocument studentDocument(UUID id, StudentContext context) {
        return new EmbeddingDocument("student", "STUDENT_PROFILE", id, context.version(),
            "retrieval_query", context.bio() + " " + String.join(" ", context.skills()));
    }

    private EmbeddingDocument jobDocument(JobSnapshot job) {
        String text = job.title() + " " + job.description() + " "
            + String.join(" ", job.mandatorySkillIds()) + " "
            + String.join(" ", job.optionalSkillIds());
        return new EmbeddingDocument(job.id().toString(), "JOB_POSITION", job.id(),
            job.version(), "retrieval_document", text);
    }

    private Map<String, Object> studentPayload(UUID id, StudentContext context, AiEmbeddingResult embedding) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", id.toString());
        payload.put("skill_ids", context.skills());
        payload.put("bio_summary", context.bio());
        addEmbedding(payload, embedding);
        return payload;
    }

    private Map<String, Object> jobPayload(JobSnapshot job, AiEmbeddingResult embedding) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", job.id().toString());
        payload.put("title", job.title());
        payload.put("description", job.description());
        payload.put("mandatory_skill_ids", job.mandatorySkillIds());
        payload.put("optional_skill_ids", job.optionalSkillIds());
        addEmbedding(payload, embedding);
        return payload;
    }

    private void addEmbedding(Map<String, Object> payload, AiEmbeddingResult embedding) {
        if (embedding == null) return;
        payload.put("embedding", embedding.embedding());
        payload.put("embedding_model", embedding.model() + "@" + embedding.modelRevision()
            + "#" + embedding.chunkPolicy());
    }

    private static List<String> ids(List<JobSkill> rows, RequirementType type) {
        return rows.stream().filter(row -> row.getRequirementType() == type)
            .map(row -> row.getSkill().getId()).distinct().toList();
    }

    private AiMatchScoreResponse response(JobSnapshot job, Map<String, Object> result, EligibilityResult eligibility) {
        BigDecimal score = mapper.extractScore(result);
        boolean scoreAvailable = Boolean.TRUE.equals(result.get("score_available"));
        String scoreLabel = determineScoreLabel(scoreAvailable, score);
        String scoreFormatted = scoreAvailable ? Math.round(score.doubleValue()) + "/100" : null;

        return AiMatchScoreResponse.builder().jobId(job.id()).jobTitle(job.title())
            .companyName(job.companyName())
            .applicationMethod(job.applicationMethod())
            .matchScore(score)
            .scoreLabel(scoreLabel)
            .scoreFormatted(scoreFormatted)
            .mandatoryScore(mapper.extractBigDecimal(result, "mandatory_score"))
            .optionalScore(mapper.extractBigDecimal(result, "optional_score"))
            .semanticScore(mapper.extractBigDecimal(result, "semantic_score"))
            .eligibilityStatus(eligibility.reasonCode())
            .eligibilityReason(eligibility.reasonMessage())
            .matchedSkills(mapper.extractStringList(result.get("matched_skills")))
            .missingSkills(mapper.extractStringList(result.get("missing_skills")))
            .explanation(mapper.extractMap(result.get("explanation")))
            .mode(String.valueOf(result.getOrDefault("mode", "unknown")))
            .scoreAvailable(scoreAvailable)
            .semanticAvailable(Boolean.TRUE.equals(result.get("semantic_available")))
            .algorithmVersion(String.valueOf(result.getOrDefault("algorithm_version", "unknown")))
            .warnings(mapper.extractStringList(result.get("warnings"))).build();
    }

    private String determineScoreLabel(boolean scoreAvailable, BigDecimal score) {
        if (!scoreAvailable) return "Chưa đủ dữ liệu";
        double val = score.doubleValue();
        if (val >= 75.0) return "Cao";
        if (val >= 45.0) return "Vừa";
        return "Thấp";
    }

    private record StudentContext(String bio, List<String> skills, String version) {}

    /** Dữ liệu tin tuyển dụng đọc sẵn trong tx, dùng được sau khi tx đóng (không lazy-load). */
    record JobSnapshot(UUID id, String title, String description, String version, String companyName,
                       ApplicationMethod applicationMethod, List<String> mandatorySkillIds,
                       List<String> optionalSkillIds) {
        static JobSnapshot of(JobPosition job, List<JobSkill> requirements) {
            return new JobSnapshot(job.getId(), job.getTitle(), Objects.toString(job.getDescription(), ""),
                String.valueOf(job.getVersion()), job.getCompany().getCompanyName(), job.getApplicationMethod(),
                ids(requirements, RequirementType.MANDATORY), ids(requirements, RequirementType.OPTIONAL));
        }
    }

    private record SingleJobInput(JobSnapshot job, EligibilityResult eligibility, StudentContext student) {}

    private record RecommendationInput(List<JobSnapshot> jobs, StudentContext student) {}
}
