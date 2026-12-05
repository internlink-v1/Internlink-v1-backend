package com.internlink.core.application.recruitment.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.recruitment.JobApplication;
import com.internlink.core.infrastructure.security.CustomUserDetail;
import com.internlink.core.presentation.recruitment.dto.request.RecordInterviewResultRequest;
import com.internlink.core.presentation.recruitment.dto.request.ScheduleInterviewRequest;
import com.internlink.core.presentation.recruitment.dto.response.InterviewRoundDto;
import com.internlink.core.shared.enums.ApplicationStatus;
import com.internlink.core.shared.enums.InterviewFormat;
import com.internlink.core.shared.enums.InterviewRoundResult;
import com.internlink.core.shared.enums.UserRole;
import com.internlink.core.shared.exception.BadRequestException;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InterviewWorkflowRulesTest extends RecruitmentTestFixture {

    private JobApplication asRepresentativeOf(ApplicationStatus status) {
        JobApplication application = application(status);
        User representative = user(UserRole.COMPANY_REP);
        representative.setCompany(application.getJob().getCompany());
        when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));
        when(userRepository.findById(representative.getId())).thenReturn(Optional.of(representative));
        when(securityGuard.currentUser()).thenReturn(CustomUserDetail.create(representative));
        return application;
    }

    private ScheduleInterviewRequest schedule(Integer clientRound) {
        return ScheduleInterviewRequest.builder()
            .roundNumber(clientRound)
            .format(InterviewFormat.OFFLINE)
            .location("Phòng họp tầng 3")
            .scheduledAt(OffsetDateTime.now().plusDays(2))
            .sendEmail(false)
            .build();
    }

    private static Map<String, Object> round(int number, InterviewRoundResult result) {
        Map<String, Object> round = new LinkedHashMap<>();
        round.put("roundNumber", number);
        round.put("format", InterviewFormat.ONLINE.name());
        round.put("scheduledAt", OffsetDateTime.now().minusDays(1).toString());
        round.put("result", result.name());
        return round;
    }

    private static RecordInterviewResultRequest result(InterviewRoundResult value) {
        return RecordInterviewResultRequest.builder().result(value).feedback("Nhận xét").build();
    }

    @Test
    void manualStatusChangeCannotEnterInterviewingWithoutRound() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.REVIEWING);

        assertThatThrownBy(() -> applicationService.updateApplicationStatus(
                application.getId(), ApplicationStatus.INTERVIEWING))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("lên lịch phỏng vấn");
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.REVIEWING);
    }

    @Test
    void roundNumberIsAssignedByServerNotClient() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.INTERVIEWING);
        application.setInterviewRounds(new ArrayList<>(List.of(
            round(1, InterviewRoundResult.PASSED), round(2, InterviewRoundResult.PASSED))));

        List<InterviewRoundDto> rounds =
            applicationService.scheduleInterview(application.getId(), schedule(1)).getInterviewRounds();

        assertThat(rounds).extracting(InterviewRoundDto::getRoundNumber).containsExactly(1, 2, 3);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.INTERVIEWING);
    }

    @Test
    void schedulingWhilePreviousRoundPendingReschedulesThatRound() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.INTERVIEWING);
        application.setInterviewRounds(new ArrayList<>(List.of(
            round(1, InterviewRoundResult.PASSED), round(2, InterviewRoundResult.PENDING))));

        List<InterviewRoundDto> rounds =
            applicationService.scheduleInterview(application.getId(), schedule(null)).getInterviewRounds();

        assertThat(rounds).hasSize(2);
        assertThat(rounds.get(1).getRoundNumber()).isEqualTo(2);
        assertThat(rounds.get(1).getFormat()).isEqualTo(InterviewFormat.OFFLINE);
        assertThat(rounds.get(1).getLocation()).isEqualTo("Phòng họp tầng 3");
    }

    @Test
    void cannotScheduleInterviewOnClosedApplication() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.OFFERED);

        assertThatThrownBy(() -> applicationService.scheduleInterview(application.getId(), schedule(null)))
            .isInstanceOf(BadRequestException.class);
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void failedResultCannotOverwriteApplicationThatAlreadyHasOffer() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.OFFERED);
        application.setInterviewRounds(new ArrayList<>(List.of(round(1, InterviewRoundResult.PENDING))));

        assertThatThrownBy(() -> applicationService.recordInterviewResult(
                application.getId(), 1, result(InterviewRoundResult.FAILED)))
            .isInstanceOf(BadRequestException.class);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.OFFERED);
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void resultIsRecordedOnlyOncePerRound() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.INTERVIEWING);
        application.setInterviewRounds(new ArrayList<>(List.of(round(1, InterviewRoundResult.PASSED))));

        assertThatThrownBy(() -> applicationService.recordInterviewResult(
                application.getId(), 1, result(InterviewRoundResult.FAILED)))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("đã có kết quả");
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.INTERVIEWING);
    }

    @Test
    void pendingIsNotAValidResult() {
        JobApplication application = asRepresentativeOf(ApplicationStatus.INTERVIEWING);
        application.setInterviewRounds(new ArrayList<>(List.of(round(1, InterviewRoundResult.PENDING))));

        assertThatThrownBy(() -> applicationService.recordInterviewResult(
                application.getId(), 1, result(InterviewRoundResult.PENDING)))
            .isInstanceOf(BadRequestException.class);
    }

    @Test
    void policyAllowsDirectInviteFromSubmittedAndBlocksTerminalStates() {
        assertThat(ApplicationStatusPolicy.canTransition(ApplicationStatus.SUBMITTED, ApplicationStatus.INTERVIEWING)).isTrue();
        assertThat(ApplicationStatusPolicy.canTransition(ApplicationStatus.INTERVIEWING, ApplicationStatus.INTERVIEWING)).isTrue();
        assertThat(ApplicationStatusPolicy.canTransition(ApplicationStatus.REJECTED, ApplicationStatus.INTERVIEWING)).isFalse();
        assertThat(ApplicationStatusPolicy.canTransition(ApplicationStatus.WITHDRAWN, ApplicationStatus.REVIEWING)).isFalse();
        assertThat(ApplicationStatusPolicy.nextRoundNumber(List.of())).isEqualTo(1);
    }
}
