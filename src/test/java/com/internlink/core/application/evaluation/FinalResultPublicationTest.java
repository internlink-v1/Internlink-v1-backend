package com.internlink.core.application.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.internlink.core.application.evaluation.impl.*;
import com.internlink.core.application.organization.TermDepartmentScope;
import com.internlink.core.application.placement.AcceptanceFormGate;
import com.internlink.core.application.placement.dossier.DossierInspector;
import com.internlink.core.application.placement.impl.PlacementTransitionValidator;
import com.internlink.core.application.system.AuditLogService;
import com.internlink.core.application.system.NotificationService;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.company.Company;
import com.internlink.core.domain.evaluation.AssessmentComponentScore;
import com.internlink.core.domain.evaluation.AssessmentScheme;
import com.internlink.core.domain.evaluation.FinalResult;
import com.internlink.core.domain.organization.Department;
import com.internlink.core.domain.organization.InternshipTerm;
import com.internlink.core.domain.placement.InternshipPlacement;
import com.internlink.core.domain.placement.InternshipReport;
import com.internlink.core.domain.placement.LearningAgreement;
import com.internlink.core.domain.system.Document;
import com.internlink.core.infrastructure.persistence.jpa.*;
import com.internlink.core.presentation.evaluation.dto.request.FinalResultRequest;
import com.internlink.core.shared.enums.*;
import com.internlink.core.shared.exception.BadRequestException;
import com.internlink.core.shared.security.SecurityGuard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

/** H7: công bố kết quả phải đi qua máy trạng thái placement, kể cả khi kết quả là KHÔNG ĐẠT. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FinalResultPublicationTest {

    @Mock private JpaInternshipPlacementRepository placementRepository;
    @Mock private JpaUserRepository userRepository;
    @Mock private SecurityGuard securityGuard;
    @Mock private JpaAssessmentComponentScoreRepository componentScoreRepository;
    @Mock private JpaWeeklyLogbookRepository logbookRepository;
    @Mock private JpaInternshipReportRepository reportRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private NotificationService notificationService;
    @Mock private JpaFinalResultRepository finalResultRepository;
    @Mock private JpaStudentRosterRepository studentRosterRepository;
    @Mock private JpaStudentProfileRepository studentProfileRepository;
    @Mock private JpaPortfolioFormRepository portfolioFormRepository;
    @Mock private JpaInternshipTermRepository termRepository;
    @Mock private JpaRubricEvaluationRepository rubricRepository;

    private final Map<UUID, FinalResult> storedResults = new HashMap<>();
    private PlacementTransitionValidator transitionValidator;
    private FinalResultServiceImpl service;
    private InternshipTerm term;
    private User lecturer;

    @BeforeEach
    void setUp() {
        transitionValidator = new PlacementTransitionValidator(finalResultRepository, mock(AcceptanceFormGate.class));
        var readiness = new FinalizationReadinessValidator(
                componentScoreRepository, logbookRepository, reportRepository, mock(DossierInspector.class));
        var termScope = new TermDepartmentScope(
                studentRosterRepository, placementRepository, mock(JpaStudentFoundApplicationRepository.class));
        var summaryBuilder = new TermEvaluationSummaryBuilder(
                placementRepository, studentRosterRepository, studentProfileRepository, finalResultRepository,
                portfolioFormRepository, componentScoreRepository, rubricRepository, mock(DossierInspector.class));
        service = new FinalResultServiceImpl(
                finalResultRepository, placementRepository, userRepository, termRepository, securityGuard,
                new FinalResultMapper(studentProfileRepository), readiness,
                new FinalResultNotificationHelper(auditLogService, notificationService), summaryBuilder,
                new FinalResultBatchPublisher(termRepository, userRepository, finalResultRepository, termScope),
                termScope, transitionValidator);

        term = InternshipTerm.builder().code("T1").termName("HK1").build();
        term.setId(UUID.randomUUID());
        lecturer = user(UserRole.LECTURER);
        when(termRepository.findById(term.getId())).thenReturn(Optional.of(term));
        when(userRepository.findById(lecturer.getId())).thenReturn(Optional.of(lecturer));
        when(placementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(finalResultRepository.save(any())).thenAnswer(inv -> {
            FinalResult r = inv.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            storedResults.put(r.getPlacement().getId(), r);
            return r;
        });
        when(finalResultRepository.findByPlacementId(any()))
                .thenAnswer(inv -> Optional.ofNullable(storedResults.get(inv.<UUID>getArgument(0))));
    }

    @Test
    void failedResultStillCompletesPlacementWhenPublished() {
        InternshipPlacement placement = readyPlacement("3.0", "3.0");

        var response = service.calculateAndFinalizeResult(lecturer.getId(),
                FinalResultRequest.builder().placementId(placement.getId()).publishImmediately(true).build());

        assertThat(response.getResultStatus()).isEqualTo(ResultStatus.FAILED);
        assertThat(placement.getStatus()).isEqualTo(PlacementStatus.COMPLETED);
        assertThat(storedResults.get(placement.getId()).getPublishedAt()).isNotNull();
    }

    @Test
    void draftDoesNotTouchPlacementStatus() {
        InternshipPlacement placement = readyPlacement("8.0", "8.0");

        service.calculateAndFinalizeResult(lecturer.getId(),
                FinalResultRequest.builder().placementId(placement.getId()).publishImmediately(false).build());

        assertThat(placement.getStatus()).isEqualTo(PlacementStatus.ACTIVE);
    }

    @Test
    void publishingFailedDraftCompletesPlacementAndNotifiesStudent() {
        InternshipPlacement placement = readyPlacement("3.0", "3.0");
        service.quickFinalizePlacement(placement.getId(), lecturer.getId());

        service.publishFinalResult(placement.getId(), lecturer.getId());

        assertThat(placement.getStatus()).isEqualTo(PlacementStatus.COMPLETED);
        verify(notificationService).publishNotification(eq(placement.getStudent().getId()),
                eq("FINAL_RESULT_PUBLISHED"), any(), any(), any(), eq(true));
    }

    @Test
    void publishingIsRejectedOncePlacementIsNoLongerActive() {
        InternshipPlacement placement = readyPlacement("8.0", "8.0");
        service.quickFinalizePlacement(placement.getId(), lecturer.getId());
        placement.setStatus(PlacementStatus.PAUSED);

        assertThatThrownBy(() -> service.publishFinalResult(placement.getId(), lecturer.getId()))
                .isInstanceOf(BadRequestException.class);
        assertThat(placement.getStatus()).isEqualTo(PlacementStatus.PAUSED);
        assertThat(storedResults.get(placement.getId()).getPublishedAt()).isNull();
    }

    @Test
    void batchPublishGoesThroughSingleFlowAndSkipsInvalidPlacements() {
        InternshipPlacement passed = readyPlacement("8.0", "8.0");
        InternshipPlacement failed = readyPlacement("3.0", "3.0");
        InternshipPlacement paused = readyPlacement("8.0", "8.0");
        service.quickFinalizePlacement(paused.getId(), lecturer.getId());
        paused.setStatus(PlacementStatus.PAUSED);
        when(placementRepository.findByTermId(term.getId())).thenReturn(List.of(passed, failed, paused));

        var response = service.publishBatchResults(term.getId(), null, lecturer.getId());

        assertThat(response.getPublishedCount()).isEqualTo(2);
        assertThat(response.getSkippedCount()).isEqualTo(1);
        assertThat(response.getMessages()).anyMatch(m -> m.contains("Không công bố được"));
        assertThat(passed.getStatus()).isEqualTo(PlacementStatus.COMPLETED);
        assertThat(failed.getStatus()).isEqualTo(PlacementStatus.COMPLETED);
        assertThat(storedResults.get(failed.getId()).getResultStatus()).isEqualTo(ResultStatus.FAILED);
        assertThat(paused.getStatus()).isEqualTo(PlacementStatus.PAUSED);
        assertThat(storedResults.get(paused.getId()).getPublishedAt()).isNull();
        verify(notificationService, times(2)).publishNotification(any(), eq("FINAL_RESULT_PUBLISHED"),
                any(), any(), any(), eq(true));
    }

    @Test
    void completionOnPublishOnlyAllowedFromActive() {
        for (PlacementStatus from : List.of(PlacementStatus.PREPARING, PlacementStatus.PAUSED,
                PlacementStatus.COMPLETED, PlacementStatus.TERMINATED, PlacementStatus.TRANSFERRED)) {
            InternshipPlacement placement = basePlacement();
            placement.setStatus(from);
            FinalResult result = FinalResult.builder().placement(placement).publishedAt(OffsetDateTime.now()).build();
            assertThatThrownBy(() -> transitionValidator.validateCompletionOnPublish(placement, result))
                    .as("từ %s", from)
                    .isInstanceOf(BadRequestException.class);
        }
    }

    @Test
    void completionOnPublishRequiresPublishedResultOfSamePlacement() {
        InternshipPlacement placement = basePlacement();
        FinalResult unpublished = FinalResult.builder().placement(placement).build();
        FinalResult otherPlacement = FinalResult.builder().placement(basePlacement()).publishedAt(OffsetDateTime.now()).build();

        assertThatThrownBy(() -> transitionValidator.validateCompletionOnPublish(placement, unpublished))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> transitionValidator.validateCompletionOnPublish(placement, otherPlacement))
                .isInstanceOf(BadRequestException.class);
        transitionValidator.validateCompletionOnPublish(placement,
                FinalResult.builder().placement(placement).publishedAt(OffsetDateTime.now()).build());
    }

    /** Placement ACTIVE, đủ báo cáo cuối kỳ và điểm 2 thành phần đã xác nhận. */
    private InternshipPlacement readyPlacement(String hostScore, String lecturerScore) {
        InternshipPlacement placement = basePlacement();
        AssessmentScheme scheme = AssessmentScheme.builder()
                .term(term)
                .components(List.of(
                        Map.of("code", "HOST", "name", "Cơ sở", "weight", "0.50", "assessorRole", "COMPANY_MENTOR"),
                        Map.of("code", "REPORT", "name", "Báo cáo", "weight", "0.50", "assessorRole", "LECTURER")))
                .requiredLogbookWeeks(0).requireMidtermReport(false).requireFinalReport(true)
                .courseCode("CT471").revision(1).status("APPROVED").build();
        scheme.setId(UUID.randomUUID());
        placement.setAssessmentScheme(scheme);

        InternshipReport report = InternshipReport.builder().placement(placement).reportType("FINAL")
                .document(Document.builder().status("ACTIVE").build()).status("APPROVED").build();
        List<AssessmentComponentScore> scores = List.of(
                AssessmentComponentScore.builder().placement(placement).componentCode("HOST")
                        .score(new BigDecimal(hostScore)).status("VERIFIED").source("ONLINE").criteriaScores(Map.of()).build(),
                AssessmentComponentScore.builder().placement(placement).componentCode("REPORT")
                        .score(new BigDecimal(lecturerScore)).status("VERIFIED").source("ONLINE").criteriaScores(Map.of()).build());

        when(placementRepository.findById(placement.getId())).thenReturn(Optional.of(placement));
        when(studentProfileRepository.findById(placement.getStudent().getId())).thenReturn(Optional.empty());
        when(logbookRepository.findByPlacementIdOrderByWeekNumberAsc(placement.getId())).thenReturn(List.of());
        when(reportRepository.findByPlacementId(placement.getId())).thenReturn(List.of(report));
        when(componentScoreRepository.findByPlacementId(placement.getId())).thenReturn(scores);
        return placement;
    }

    private InternshipPlacement basePlacement() {
        User student = user(UserRole.STUDENT);
        Company company = Company.builder().companyName("Acme").taxCode("123").address(Map.of()).build();
        company.setId(UUID.randomUUID());
        Department department = Department.builder().code(UUID.randomUUID().toString()).name("CNTT").contactEmail("it@example.com").build();
        department.setId(UUID.randomUUID());
        LearningAgreement agreement = LearningAgreement.builder().student(student).company(company)
                .department(department).targetCredits(10).learningObjectives("Objectives").build();
        agreement.setId(UUID.randomUUID());
        InternshipPlacement value = InternshipPlacement.builder()
                .agreement(agreement).student(student).company(company).mentor(user(UserRole.COMPANY_MENTOR))
                .lecturer(lecturer).term(term).totalHoursWorked(BigDecimal.ZERO).status(PlacementStatus.ACTIVE).build();
        value.setId(UUID.randomUUID());
        return value;
    }

    private static User user(UserRole role) {
        User value = User.builder().email(UUID.randomUUID() + "@example.com").passwordHash("hash")
                .fullName("SV " + role).role(role).build();
        value.setId(UUID.randomUUID());
        return value;
    }
}
