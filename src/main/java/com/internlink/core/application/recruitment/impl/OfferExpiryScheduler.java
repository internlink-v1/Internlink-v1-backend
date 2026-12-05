package com.internlink.core.application.recruitment.impl;

import com.internlink.core.shared.time.AppTime;
import com.internlink.core.infrastructure.persistence.jdbc.ClusterJobLock;
import com.internlink.core.application.recruitment.PlacementOfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/** Định kỳ hết hạn các offer SV không phản hồi đúng hạn, không đợi SV bấm mới phát hiện. */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "internlink.offers.expiry-enabled", havingValue = "true", matchIfMissing = true)
public class OfferExpiryScheduler {

    private final PlacementOfferService offerService;
    private final ClusterJobLock lock;

    @Scheduled(cron = "${internlink.offers.expiry-cron:0 */15 * * * *}", zone = AppTime.ZONE_ID)
    public void tick() {
        lock.runExclusively("offer-expiry", () -> offerService.expireOverdueOffers(OffsetDateTime.now()));
    }
}
