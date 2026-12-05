package com.internlink.core.application.recruitment.impl;

import com.internlink.core.domain.recruitment.PlacementOffer;
import com.internlink.core.presentation.recruitment.dto.response.PlacementOfferResponse;

final class PlacementOfferResponseMapper {

    private PlacementOfferResponseMapper() {
    }

    static PlacementOfferResponse toResponse(PlacementOffer entity) {
        return PlacementOfferResponse.builder()
            .id(entity.getId())
            .applicationId(entity.getApplication().getId())
            .studentId(entity.getApplication().getStudent().getId())
            .studentName(entity.getApplication().getStudent().getFullName())
            .jobTitle(entity.getApplication().getJob().getTitle())
            .companyName(entity.getApplication().getJob().getCompany().getCompanyName())
            .proposedMentorId(entity.getProposedMentor() != null ? entity.getProposedMentor().getId() : null)
            .proposedMentorName(entity.getProposedMentor() != null ? entity.getProposedMentor().getFullName() : null)
            .startDate(entity.getStartDate())
            .endDate(entity.getEndDate())
            .stipend(entity.getStipend())
            .termsSnapshot(entity.getTermsSnapshot())
            .status(entity.getStatus())
            .expiresAt(entity.getExpiresAt())
            .respondedAt(entity.getRespondedAt())
            .createdAt(entity.getCreatedAt())
            .build();
    }
}
