package com.internlink.core.application.recruitment.impl;

import com.internlink.core.domain.recruitment.JobApplication;
import com.internlink.core.domain.recruitment.PlacementOffer;
import com.internlink.core.infrastructure.persistence.jpa.JpaJobApplicationRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaPlacementOfferRepository;
import com.internlink.core.shared.enums.ApplicationStatus;
import com.internlink.core.shared.enums.OfferStatus;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Offer quá hạn phản hồi: offer → EXPIRED, hồ sơ OFFERED → REJECTED (đóng hồ sơ, trả lại lượt ứng tuyển
 * cho SV), nhả chỗ đã giữ của vị trí và báo cho SV lẫn công ty.
 */
class OfferExpiryHandler {

    private final JpaPlacementOfferRepository offerRepository;
    private final JpaJobApplicationRepository applicationRepository;
    private final RedisJobSlotService slotService;
    private final OfferNotifier notifier;

    OfferExpiryHandler(JpaPlacementOfferRepository offerRepository,
                       JpaJobApplicationRepository applicationRepository,
                       RedisJobSlotService slotService,
                       OfferNotifier notifier) {
        this.offerRepository = offerRepository;
        this.applicationRepository = applicationRepository;
        this.slotService = slotService;
        this.notifier = notifier;
    }

    boolean isOverdue(PlacementOffer offer, OffsetDateTime now) {
        return offer.getStatus() == OfferStatus.SENT
            && offer.getExpiresAt() != null && now.isAfter(offer.getExpiresAt());
    }

    void expire(PlacementOffer offer) {
        offer.setStatus(OfferStatus.EXPIRED);
        offerRepository.save(offer);
        JobApplication application = offer.getApplication();
        closeApplication(application);
        slotService.releaseSlot(application.getJob().getId());

        String jobTitle = application.getJob().getTitle();
        notifier.notifyStudent(application, "OFFER_EXPIRED", "Lời mời thực tập đã hết hạn",
            "Lời mời cho vị trí '" + jobTitle + "' đã quá hạn phản hồi và bị đóng.", "/offers/" + offer.getId());
        notifier.notifyCompany(application, "OFFER_EXPIRED", "Lời mời thực tập đã hết hạn",
            "Sinh viên " + application.getStudent().getFullName() + " không phản hồi offer vị trí '"
                + jobTitle + "' trước hạn. Chỗ đã giữ được trả lại.", "/offers/" + offer.getId());
    }

    /** Quét định kỳ: hết hạn các offer quá hạn và gỡ các hồ sơ còn kẹt OFFERED do dữ liệu cũ. */
    int expireOverdue(OffsetDateTime now) {
        List<PlacementOffer> overdue = offerRepository.findByStatusAndExpiresAtBefore(OfferStatus.SENT, now);
        overdue.forEach(this::expire);
        offerRepository.findByStatusAndApplicationStatus(OfferStatus.EXPIRED, ApplicationStatus.OFFERED)
            .forEach(o -> closeApplication(o.getApplication()));
        return overdue.size();
    }

    private void closeApplication(JobApplication application) {
        if (application.getStatus() == ApplicationStatus.OFFERED) {
            application.setStatus(ApplicationStatus.REJECTED);
            applicationRepository.save(application);
        }
    }
}
