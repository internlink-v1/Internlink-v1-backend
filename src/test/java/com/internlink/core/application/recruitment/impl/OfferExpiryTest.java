package com.internlink.core.application.recruitment.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.recruitment.JobApplication;
import com.internlink.core.domain.recruitment.PlacementOffer;
import com.internlink.core.infrastructure.security.CustomUserDetail;
import com.internlink.core.shared.enums.ApplicationStatus;
import com.internlink.core.shared.enums.OfferStatus;
import com.internlink.core.shared.enums.UserRole;
import com.internlink.core.shared.exception.BadRequestException;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class OfferExpiryTest extends RecruitmentTestFixture {

    private PlacementOffer offer(JobApplication application, OffsetDateTime expiresAt, OfferStatus status) {
        PlacementOffer value = PlacementOffer.builder()
            .application(application)
            .startDate(LocalDate.now().plusDays(1))
            .endDate(LocalDate.now().plusMonths(3))
            .expiresAt(expiresAt)
            .status(status)
            .termsSnapshot(Map.of())
            .build();
        value.setId(UUID.randomUUID());
        return value;
    }

    private RedisJobSlotService slots;
    private PlacementOfferServiceImpl service() {
        slots = mock(RedisJobSlotService.class);
        return new PlacementOfferServiceImpl(offerRepository, applicationRepository, jobRepository,
            studentRosterRepository, userRepository, placementEligibility, securityGuard, auditLogService,
            notificationService, slots);
    }

    private User rep(JobApplication application) {
        User rep = user(UserRole.COMPANY_REP);
        rep.setCompany(application.getJob().getCompany());
        return rep;
    }

    @Test
    void schedulerExpiresOverdueOfferAndClosesApplication() {
        PlacementOfferServiceImpl service = service();
        JobApplication application = application(ApplicationStatus.OFFERED);
        PlacementOffer overdue = offer(application, OffsetDateTime.now().minusHours(1), OfferStatus.SENT);
        User rep1 = rep(application);
        User rep2 = rep(application);
        when(offerRepository.findByStatusAndExpiresAtBefore(eq(OfferStatus.SENT), any()))
            .thenReturn(List.of(overdue));
        when(offerRepository.findByStatusAndApplicationStatus(OfferStatus.EXPIRED, ApplicationStatus.OFFERED))
            .thenReturn(List.of());
        when(userRepository.findByCompanyIdAndRole(application.getJob().getCompany().getId(), UserRole.COMPANY_REP))
            .thenReturn(List.of(rep1, rep2));

        assertThat(service.expireOverdueOffers(OffsetDateTime.now())).isEqualTo(1);

        assertThat(overdue.getStatus()).isEqualTo(OfferStatus.EXPIRED);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        verify(slots).releaseSlot(application.getJob().getId());
        verify(notificationService).sendNotification(eq(application.getStudent().getId()), eq("OFFER_EXPIRED"),
            anyString(), anyString(), anyString());
        verify(notificationService).sendNotification(eq(rep1.getId()), eq("OFFER_EXPIRED"),
            anyString(), anyString(), anyString());
        verify(notificationService).sendNotification(eq(rep2.getId()), eq("OFFER_EXPIRED"),
            anyString(), anyString(), anyString());
    }

    @Test
    void schedulerUnsticksApplicationsOfAlreadyExpiredOffers() {
        PlacementOfferServiceImpl service = service();
        JobApplication stuck = application(ApplicationStatus.OFFERED);
        PlacementOffer old = offer(stuck, OffsetDateTime.now().minusDays(3), OfferStatus.EXPIRED);
        when(offerRepository.findByStatusAndExpiresAtBefore(eq(OfferStatus.SENT), any())).thenReturn(List.of());
        when(offerRepository.findByStatusAndApplicationStatus(OfferStatus.EXPIRED, ApplicationStatus.OFFERED))
            .thenReturn(List.of(old));

        assertThat(service.expireOverdueOffers(OffsetDateTime.now())).isZero();

        assertThat(stuck.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        verify(applicationRepository).save(stuck);
        verifyNoInteractions(notificationService);
    }

    @Test
    void lateResponseExpiresOfferAndClosesApplication() {
        PlacementOfferServiceImpl service = service();
        JobApplication application = application(ApplicationStatus.OFFERED);
        PlacementOffer overdue = offer(application, OffsetDateTime.now().minusMinutes(5), OfferStatus.SENT);
        when(offerRepository.findById(overdue.getId())).thenReturn(Optional.of(overdue));
        when(securityGuard.currentUser()).thenReturn(CustomUserDetail.create(application.getStudent()));

        assertThatThrownBy(() -> service.respondToOffer(overdue.getId(), OfferStatus.ACCEPTED))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("hết hạn");

        assertThat(overdue.getStatus()).isEqualTo(OfferStatus.EXPIRED);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        verify(slots).releaseSlot(application.getJob().getId());
    }

    @Test
    void offerResponseNotifiesEveryCompanyRepresentative() {
        PlacementOfferServiceImpl service = service();
        JobApplication application = application(ApplicationStatus.OFFERED);
        PlacementOffer sent = offer(application, OffsetDateTime.now().plusDays(1), OfferStatus.SENT);
        User rep1 = rep(application);
        User rep2 = rep(application);
        User inactive = rep(application);
        inactive.setIsActive(false);
        when(offerRepository.findById(sent.getId())).thenReturn(Optional.of(sent));
        when(securityGuard.currentUser()).thenReturn(CustomUserDetail.create(application.getStudent()));
        when(userRepository.findByCompanyIdAndRole(application.getJob().getCompany().getId(), UserRole.COMPANY_REP))
            .thenReturn(List.of(rep1, rep2, inactive));

        service.respondToOffer(sent.getId(), OfferStatus.DECLINED);

        verify(notificationService).sendNotification(eq(rep1.getId()), eq("OFFER_RESPONSE"),
            anyString(), anyString(), anyString());
        verify(notificationService).sendNotification(eq(rep2.getId()), eq("OFFER_RESPONSE"),
            anyString(), anyString(), anyString());
        verify(notificationService, never()).sendNotification(eq(inactive.getId()), any(),
            any(), any(), any());
    }

    @Test
    void offerResponseFallsBackToJobCreatorWhenCompanyHasNoRepresentative() {
        PlacementOfferServiceImpl service = service();
        JobApplication application = application(ApplicationStatus.OFFERED);
        User creator = user(UserRole.FACULTY_ADMIN);
        application.getJob().setCreatedBy(creator);
        PlacementOffer sent = offer(application, OffsetDateTime.now().plusDays(1), OfferStatus.SENT);
        when(offerRepository.findById(sent.getId())).thenReturn(Optional.of(sent));
        when(securityGuard.currentUser()).thenReturn(CustomUserDetail.create(application.getStudent()));
        when(userRepository.findByCompanyIdAndRole(any(), eq(UserRole.COMPANY_REP))).thenReturn(List.of());

        service.respondToOffer(sent.getId(), OfferStatus.DECLINED);

        verify(notificationService).sendNotification(eq(creator.getId()), eq("OFFER_RESPONSE"),
            anyString(), anyString(), anyString());
    }
}
