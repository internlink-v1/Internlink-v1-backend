package com.internlink.core.application.placement.impl;

import com.internlink.core.application.placement.LearningAgreementService;
import com.internlink.core.application.placement.PlacementEligibilityService;
import com.internlink.core.application.system.AuditLogService;
import com.internlink.core.application.system.NotificationService;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.organization.Department;
import com.internlink.core.domain.placement.LearningAgreement;
import com.internlink.core.domain.recruitment.PlacementOffer;
import com.internlink.core.infrastructure.persistence.jpa.JpaLearningAgreementRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaPlacementOfferRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaStudentProfileRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;
import com.internlink.core.presentation.placement.dto.request.AgreementUpdateRequest;
import com.internlink.core.presentation.placement.dto.request.LearningAgreementRequest;
import com.internlink.core.presentation.placement.dto.response.LearningAgreementResponse;
import com.internlink.core.shared.enums.AgreementStatus;
import com.internlink.core.shared.enums.OfferStatus;
import com.internlink.core.shared.enums.UserRole;
import com.internlink.core.shared.exception.BadRequestException;
import com.internlink.core.shared.exception.ForbiddenException;
import com.internlink.core.shared.exception.ResourceNotFoundException;
import com.internlink.core.shared.security.SecurityGuard;
import com.internlink.core.shared.security.ResourceAuthorization;
import com.internlink.core.shared.security.TermGuard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningAgreementServiceImpl implements LearningAgreementService {

    private final JpaLearningAgreementRepository agreementRepository;
    private final JpaPlacementOfferRepository offerRepository;
    private final JpaUserRepository userRepository;
    private final JpaStudentProfileRepository studentProfileRepository;
    private final PlacementEligibilityService placementEligibility;
    private final SecurityGuard securityGuard;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public LearningAgreementResponse getAgreementById(UUID id) {
        LearningAgreement agreement = agreementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("LearningAgreement", "id", id));
        ResourceAuthorization.require(ResourceAuthorization.canReadAgreement(currentActor(), agreement));
        return mapToResponse(agreement);
    }

    @Override
    @Transactional(readOnly = true)
    public LearningAgreementResponse getAgreementByOfferId(UUID offerId) {
        LearningAgreement agreement = agreementRepository.findByOfferId(offerId)
            .orElseThrow(() -> new ResourceNotFoundException("LearningAgreement", "offerId", offerId));
        ResourceAuthorization.require(ResourceAuthorization.canReadAgreement(currentActor(), agreement));
        return mapToResponse(agreement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningAgreementResponse> getAgreementsByStudent(UUID studentId) {
        User actor = currentActor();
        ResourceAuthorization.require(ResourceAuthorization.isAdmin(actor) || actor.getId().equals(studentId));
        return mapToResponses(agreementRepository.findByStudentId(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningAgreementResponse> getAgreementsForOwnCompany() {
        User actor = currentActor();
        ResourceAuthorization.require(actor.getRole() == UserRole.COMPANY_REP && actor.getCompany() != null);
        return mapToResponses(agreementRepository.findByCompanyId(actor.getCompany().getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningAgreementResponse> getAgreementsByDepartment(UUID departmentId, AgreementStatus status) {
        ResourceAuthorization.require(ResourceAuthorization.managesDepartment(currentActor(), departmentId));
        List<LearningAgreement> agreements = status == null
            ? agreementRepository.findByDepartmentId(departmentId)
            : agreementRepository.findByDepartmentIdAndStatus(departmentId, status);
        return mapToResponses(agreements);
    }

    @Override
    @Transactional
    public LearningAgreementResponse createAgreement(UUID studentId, LearningAgreementRequest request) {
        PlacementOffer offer = offerRepository.findById(request.getOfferId())
            .orElseThrow(() -> new ResourceNotFoundException("PlacementOffer", "id", request.getOfferId()));
        TermGuard.requireNotClosed(offer.getApplication().getJob().getTerm());

        if (offer.getStatus() != OfferStatus.ACCEPTED) {
            throw new BadRequestException("Chỉ có thể tạo Thỏa thuận học tập cho Offer đã được chấp nhận (ACCEPTED)");
        }

        if (!offer.getApplication().getStudent().getId().equals(studentId)) {
            throw new BadRequestException("Offer không thuộc về sinh viên hiện tại");
        }

        if (agreementRepository.findByOfferId(request.getOfferId()).isPresent()) {
            throw new BadRequestException("Đã tồn tại Thỏa thuận học tập cho Offer này");
        }

        // Đảm bảo sinh viên chưa có placement live trong kỳ (hoặc nếu là fresher giữ việc làm ngoài thì không tạo agreement)
        var term = offer.getApplication().getJob().getTerm();
        if (term != null) {
            placementEligibility.requireNoLivePlacement(studentId, term.getId());
        }

        User student = offer.getApplication().getStudent();
        // Khoa quản lý thỏa thuận = khoa của sinh viên (tin tuyển dụng là cấp Trường).
        Department department = student.getDepartment();
        if (department == null) {
            throw new BadRequestException("Tài khoản sinh viên chưa gắn với khoa quản lý ngành");
        }

        LearningAgreement agreement = LearningAgreement.builder()
            .offer(offer)
            .student(student)
            .company(offer.getApplication().getJob().getCompany())
            .department(department)
            .targetCredits(request.getTargetCredits())
            .learningObjectives(request.getLearningObjectives())
            .status(AgreementStatus.DRAFT)
            .build();

        LearningAgreement saved = agreementRepository.save(agreement);

        auditLogService.logAction(
            studentId,
            "CREATE_AGREEMENT",
            "LearningAgreement",
            saved.getId(),
            "SUCCESS",
            Map.of("offerId", request.getOfferId()),
            null
        );

        notificationService.sendNotification(
            studentId,
            "AGREEMENT_CREATED",
            "Thỏa thuận học tập đã khởi tạo",
            "Thỏa thuận học tập 3 bên đã được tạo. Vui lòng ký số để hoàn tất.",
            "/agreements/" + saved.getId()
        );

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public LearningAgreementResponse signAgreement(UUID id, String signerRole, Map<String, Object> signatureData) {
        LearningAgreement agreement = agreementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("LearningAgreement", "id", id));
        if (agreement.getOffer() != null
            && agreement.getOffer().getApplication() != null
            && agreement.getOffer().getApplication().getJob() != null) {
            TermGuard.requireNotClosed(agreement.getOffer().getApplication().getJob().getTerm());
        }

        if (agreement.getStatus() == AgreementStatus.APPROVED || agreement.getStatus() == AgreementStatus.CANCELLED) {
            throw new BadRequestException("Thỏa thuận đã hoàn tất hoặc đã hủy, không thể ký lại");
        }
        if (agreement.getStatus() == AgreementStatus.REVISION_REQUESTED) {
            throw new BadRequestException("Khoa đang yêu cầu chỉnh sửa thỏa thuận; sinh viên cần cập nhật nội dung trước khi các bên ký lại");
        }
        if (signatureData == null || signatureData.isEmpty()) {
            throw new BadRequestException("Dữ liệu chữ ký không được để trống");
        }

        var currentUser = securityGuard.currentUser();
        UUID currentUserId = currentUser.getId();
        UserRole actualRole = currentUser.getRole();
        // Người ký và thời điểm ký do máy chủ ghi, không tin dữ liệu client gửi lên.
        Map<String, Object> stamped = new java.util.LinkedHashMap<>(signatureData);
        stamped.remove("signatureData");
        stamped.put("role", actualRole.name());
        stamped.put("signedBy", currentActor().getFullName());
        stamped.put("signedAt", java.time.OffsetDateTime.now().toString());
        signatureData = stamped;

        switch (actualRole) {
            case STUDENT -> {
                if (!agreement.getStudent().getId().equals(currentUserId)) {
                    throw new ForbiddenException(
                        "Bạn chỉ có thể ký thỏa thuận học tập của chính mình"
                    );
                }
                agreement.setStudentSignature(signatureData);
            }
            case COMPANY_REP -> {
                if (!ResourceAuthorization.representsCompany(currentActor(), agreement.getCompany().getId())) {
                    throw new ForbiddenException(
                        "Bạn chỉ có thể ký thỏa thuận học tập của doanh nghiệp mình"
                    );
                }
                agreement.setCompanySignature(signatureData);
            }
            case FACULTY_ADMIN, ADMIN -> {
                ResourceAuthorization.require(ResourceAuthorization.managesDepartment(
                    currentActor(), com.internlink.core.shared.security.DepartmentScope.id(agreement.getDepartment())));
                agreement.setFacultySignature(signatureData);
            }
            default -> throw new ForbiddenException(
                "Vai trò " + actualRole + " không có thẩm quyền ký thỏa thuận học tập"
            );
        }

        boolean fullySigned = agreement.getStudentSignature() != null
            && agreement.getCompanySignature() != null
            && agreement.getFacultySignature() != null;

        if (fullySigned) {
            agreement.setStatus(AgreementStatus.APPROVED);
        } else {
            agreement.setStatus(AgreementStatus.PENDING_SIGNATURES);
        }

        LearningAgreement saved = agreementRepository.save(agreement);

        auditLogService.logAction(
            currentUserId,
            "SIGN_AGREEMENT_" + actualRole.name(),
            "LearningAgreement",
            saved.getId(),
            "SUCCESS",
            Map.of("status", saved.getStatus().name()),
            null
        );

        if (fullySigned) {
            UUID studentId = agreement.getStudent().getId();
            notificationService.sendNotification(
                studentId,
                "AGREEMENT_APPROVED",
                "Thỏa thuận học tập đã được duyệt",
                "Thỏa thuận 3 bên của bạn đã hoàn tất chữ ký và được phê duyệt chính thức.",
                "/agreements/" + saved.getId()
            );

            var jobCreatedBy = agreement.getOffer().getApplication().getJob().getCreatedBy();
            if (jobCreatedBy != null) {
                notificationService.sendNotification(
                    jobCreatedBy.getId(),
                    "AGREEMENT_APPROVED",
                    "Thỏa thuận học tập đã hoàn tất",
                    "Thỏa thuận 3 bên với sinh viên " + agreement.getStudent().getFullName() + " đã hoàn tất chữ ký.",
                    "/agreements/" + saved.getId()
                );
            }
        }

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public LearningAgreementResponse reviewAgreementByFaculty(UUID id, AgreementStatus status, String reason) {
        LearningAgreement agreement = agreementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("LearningAgreement", "id", id));
        requireTermOpen(agreement);
        User reviewer = currentActor();
        ResourceAuthorization.require(ResourceAuthorization.managesDepartment(
            reviewer, agreement.getDepartment().getId()));

        if (status != AgreementStatus.REVISION_REQUESTED && status != AgreementStatus.CANCELLED) {
            throw new BadRequestException("Kết quả rà soát chỉ có thể là REVISION_REQUESTED hoặc CANCELLED");
        }
        String note = reason == null ? "" : reason.trim();
        if (note.isEmpty()) {
            throw new BadRequestException("Cần nêu lý do yêu cầu chỉnh sửa hoặc hủy thỏa thuận");
        }
        // Thỏa thuận đã ký đủ thì placement có thể đã được kích hoạt: không được mở lại hay hủy ở đây.
        AgreementStatus current = agreement.getStatus();
        boolean reviewable = current == AgreementStatus.DRAFT || current == AgreementStatus.PENDING_SIGNATURES
            || (status == AgreementStatus.CANCELLED && current == AgreementStatus.REVISION_REQUESTED);
        if (!reviewable) {
            throw new BadRequestException(current == AgreementStatus.REVISION_REQUESTED
                ? "Thỏa thuận đang chờ sinh viên chỉnh sửa"
                : "Chỉ rà soát thỏa thuận đang chờ ký; thỏa thuận đã hoàn tất hoặc đã hủy không thể thay đổi");
        }

        if (status == AgreementStatus.REVISION_REQUESTED) {
            // Nội dung sẽ thay đổi nên mọi chữ ký cũ mất hiệu lực, các bên ký lại sau khi SV sửa.
            clearSignatures(agreement);
        }
        appendAmendment(agreement, status.name(), reviewer, note, null);
        agreement.setStatus(status);
        LearningAgreement saved = agreementRepository.save(agreement);

        auditLogService.logAction(
            reviewer.getId(),
            "REVIEW_AGREEMENT_" + status.name(),
            "LearningAgreement",
            saved.getId(),
            "SUCCESS",
            Map.of("status", status.name(), "previousStatus", current.name(), "reason", note),
            null
        );

        String link = "/agreements/" + saved.getId();
        if (status == AgreementStatus.REVISION_REQUESTED) {
            notificationService.sendNotification(
                agreement.getStudent().getId(),
                "AGREEMENT_REVISION",
                "Yêu cầu chỉnh sửa thỏa thuận học tập",
                "Khoa yêu cầu chỉnh sửa thỏa thuận học tập: " + note
                    + ". Vui lòng cập nhật nội dung; các bên sẽ ký lại sau khi bạn chỉnh sửa.",
                link
            );
            notifyCompany(agreement, "AGREEMENT_REVISION", "Thỏa thuận học tập cần ký lại",
                "Khoa yêu cầu chỉnh sửa thỏa thuận với sinh viên " + agreement.getStudent().getFullName()
                    + ". Chữ ký trước đó đã bị hủy, vui lòng ký lại sau khi sinh viên cập nhật.", link);
        } else {
            notificationService.sendNotification(
                agreement.getStudent().getId(),
                "AGREEMENT_CANCELLED",
                "Thỏa thuận học tập đã bị hủy",
                "Khoa đã hủy thỏa thuận học tập của bạn. Lý do: " + note,
                link
            );
            notifyCompany(agreement, "AGREEMENT_CANCELLED", "Thỏa thuận học tập đã bị hủy",
                "Khoa đã hủy thỏa thuận với sinh viên " + agreement.getStudent().getFullName() + ". Lý do: " + note, link);
        }

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public LearningAgreementResponse updateAgreement(UUID id, AgreementUpdateRequest request) {
        LearningAgreement agreement = agreementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("LearningAgreement", "id", id));
        requireTermOpen(agreement);
        User student = currentActor();
        if (!agreement.getStudent().getId().equals(student.getId())) {
            throw new ForbiddenException("Bạn chỉ có thể chỉnh sửa thỏa thuận học tập của chính mình");
        }
        AgreementStatus current = agreement.getStatus();
        if (current != AgreementStatus.DRAFT && current != AgreementStatus.REVISION_REQUESTED) {
            throw new BadRequestException("Chỉ sửa được thỏa thuận còn nháp hoặc đang được Khoa yêu cầu chỉnh sửa");
        }

        Map<String, Object> changes = new java.util.LinkedHashMap<>();
        String objectives = request.learningObjectives().trim();
        if (!java.util.Objects.equals(agreement.getTargetCredits(), request.targetCredits())) {
            changes.put("targetCredits", Map.of("from", agreement.getTargetCredits(), "to", request.targetCredits()));
        }
        if (!java.util.Objects.equals(agreement.getLearningObjectives(), objectives)) {
            changes.put("learningObjectives", Map.of("from", agreement.getLearningObjectives(), "to", objectives));
        }
        if (changes.isEmpty() && current == AgreementStatus.REVISION_REQUESTED) {
            throw new BadRequestException("Nội dung chưa thay đổi so với bản Khoa yêu cầu chỉnh sửa");
        }

        agreement.setTargetCredits(request.targetCredits());
        agreement.setLearningObjectives(objectives);
        clearSignatures(agreement);
        appendAmendment(agreement, "STUDENT_UPDATED", student, null, changes);
        agreement.setStatus(AgreementStatus.DRAFT);
        LearningAgreement saved = agreementRepository.save(agreement);

        auditLogService.logAction(
            student.getId(),
            "UPDATE_AGREEMENT",
            "LearningAgreement",
            saved.getId(),
            "SUCCESS",
            Map.of("previousStatus", current.name(), "changedFields", List.copyOf(changes.keySet())),
            null
        );

        if (current == AgreementStatus.REVISION_REQUESTED) {
            String link = "/agreements/" + saved.getId();
            String body = "Sinh viên " + student.getFullName()
                + " đã cập nhật thỏa thuận học tập theo yêu cầu của Khoa. Vui lòng xem và ký lại.";
            notifyCompany(agreement, "AGREEMENT_UPDATED", "Thỏa thuận học tập đã được chỉnh sửa", body, link);
            userRepository.findByDepartmentIdAndRole(agreement.getDepartment().getId(), UserRole.FACULTY_ADMIN)
                .forEach(admin -> notificationService.sendNotification(
                    admin.getId(), "AGREEMENT_UPDATED", "Thỏa thuận học tập đã được chỉnh sửa", body, link));
        }

        return mapToResponse(saved);
    }

    private void requireTermOpen(LearningAgreement agreement) {
        if (agreement.getOffer() != null
            && agreement.getOffer().getApplication() != null
            && agreement.getOffer().getApplication().getJob() != null) {
            TermGuard.requireNotClosed(agreement.getOffer().getApplication().getJob().getTerm());
        }
    }

    private static void clearSignatures(LearningAgreement agreement) {
        agreement.setStudentSignature(null);
        agreement.setCompanySignature(null);
        agreement.setFacultySignature(null);
    }

    /** Ghi vết vào cột amendments (jsonb) để mọi bên xem được lịch sử rà soát và chỉnh sửa. */
    private static void appendAmendment(LearningAgreement agreement, String type, User actor,
                                        String reason, Map<String, Object> changes) {
        Map<String, Object> entry = new java.util.LinkedHashMap<>();
        entry.put("type", type);
        entry.put("actorId", actor.getId().toString());
        entry.put("actorName", actor.getFullName());
        entry.put("actorRole", actor.getRole().name());
        entry.put("at", java.time.OffsetDateTime.now().toString());
        if (reason != null) entry.put("reason", reason);
        if (changes != null && !changes.isEmpty()) entry.put("changes", changes);
        List<Map<String, Object>> history = new java.util.ArrayList<>(
            agreement.getAmendments() == null ? List.of() : agreement.getAmendments());
        history.add(entry);
        agreement.setAmendments(history);
    }

    private void notifyCompany(LearningAgreement agreement, String type, String title, String body, String link) {
        if (agreement.getCompany() == null) return;
        userRepository.findByCompanyIdAndRole(agreement.getCompany().getId(), UserRole.COMPANY_REP)
            .forEach(rep -> notificationService.sendNotification(rep.getId(), type, title, body, link));
    }


    private LearningAgreementResponse mapToResponse(LearningAgreement entity) {
        return mapToResponses(List.of(entity)).getFirst();
    }

    /** L7: tra mã SV cho cả danh sách bằng một truy vấn thay vì một truy vấn/thỏa thuận. */
    private List<LearningAgreementResponse> mapToResponses(List<LearningAgreement> agreements) {
        var studentIds = agreements.stream().map(a -> a.getStudent().getId()).distinct().toList();
        Map<UUID, String> codes = new java.util.HashMap<>();
        studentProfileRepository.findAllById(studentIds)
            .forEach(profile -> codes.put(profile.getUserId(), profile.getStudentCode()));
        return agreements.stream()
            .map(a -> LearningAgreementResponses.toResponse(a, codes.get(a.getStudent().getId())))
            .toList();
    }

    private User currentActor() {
        UUID actorId = securityGuard.currentUser().getId();
        return userRepository.findById(actorId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", actorId));
    }

}
