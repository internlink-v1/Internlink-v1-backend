package com.internlink.core.application.placement.impl;

import com.internlink.core.domain.placement.LearningAgreement;
import com.internlink.core.presentation.placement.dto.response.LearningAgreementResponse;
import com.internlink.core.shared.enums.AgreementStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Chuyển LearningAgreement → response. Mã SV được truyền vào (tra theo lô ở service, tránh N+1 — L7). */
final class LearningAgreementResponses {
    private LearningAgreementResponses() {}

    static LearningAgreementResponse toResponse(LearningAgreement entity, String studentCode) {
        UUID termId = (entity.getOffer() != null
                && entity.getOffer().getApplication() != null
                && entity.getOffer().getApplication().getJob() != null
                && entity.getOffer().getApplication().getJob().getTerm() != null)
                ? entity.getOffer().getApplication().getJob().getTerm().getId()
                : null;

        return LearningAgreementResponse.builder()
            .id(entity.getId())
            .offerId(entity.getOffer().getId())
            .termId(termId)
            .studentId(entity.getStudent().getId())
            .studentName(entity.getStudent().getFullName())
            .studentCode(studentCode)
            .companyId(entity.getCompany().getId())
            .companyName(entity.getCompany().getCompanyName())
            .departmentId(entity.getDepartment().getId())
            .departmentName(entity.getDepartment().getName())
            .targetCredits(entity.getTargetCredits())
            .learningObjectives(entity.getLearningObjectives())
            .status(entity.getStatus())
            .studentSignature(entity.getStudentSignature())
            .companySignature(entity.getCompanySignature())
            .facultySignature(entity.getFacultySignature())
            .documentId(entity.getDocument() != null ? entity.getDocument().getId() : null)
            .startDate(entity.getOffer().getStartDate())
            .endDate(entity.getOffer().getEndDate())
            .jobTitle(entity.getOffer().getApplication() != null && entity.getOffer().getApplication().getJob() != null
                ? entity.getOffer().getApplication().getJob().getTitle() : null)
            .mentorName(entity.getOffer().getProposedMentor() != null ? entity.getOffer().getProposedMentor().getFullName() : null)
            .mentorEmail(entity.getOffer().getProposedMentor() != null ? entity.getOffer().getProposedMentor().getEmail() : null)
            .studentSignedAt(signedAt(entity.getStudentSignature(), entity))
            .companySignedAt(signedAt(entity.getCompanySignature(), entity))
            .facultySignedAt(signedAt(entity.getFacultySignature(), entity))
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .revisionNote(latestRevisionNote(entity))
            .amendments(entity.getAmendments() == null ? List.of() : entity.getAmendments())
            .build();
    }

    /** Lý do của lần Khoa yêu cầu chỉnh sửa gần nhất, chỉ hiển thị khi thỏa thuận còn chờ SV sửa. */
    static String latestRevisionNote(LearningAgreement entity) {
        if (entity.getStatus() != AgreementStatus.REVISION_REQUESTED || entity.getAmendments() == null) return null;
        for (int i = entity.getAmendments().size() - 1; i >= 0; i--) {
            var entry = entity.getAmendments().get(i);
            if (AgreementStatus.REVISION_REQUESTED.name().equals(entry.get("type"))) {
                Object reason = entry.get("reason");
                return reason != null ? reason.toString() : null;
            }
        }
        return null;
    }

    /** Thời điểm ký trong chữ ký; chữ ký cũ không ghi thời điểm thì lấy lần cập nhật cuối của thỏa thuận. */
    static String signedAt(Map<String, Object> signature, LearningAgreement entity) {
        if (signature == null || signature.isEmpty()) return null;
        Object value = signature.get("signedAt");
        if (value == null && signature.get("signatureData") instanceof Map<?, ?> nested) value = nested.get("signedAt");
        if (value != null) return value.toString();
        return entity.getUpdatedAt() != null ? entity.getUpdatedAt().toString() : null;
    }
}
