package com.internlink.core.application.ai_matching.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.internlink.core.application.ai_matching.EligibilityResult;
import com.internlink.core.application.ai_matching.RecommendationCandidateService;
import com.internlink.core.application.ai_matching.RecommendationEligibilityService;
import com.internlink.core.domain.ai_matching.AiRun;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.company.Company;
import com.internlink.core.domain.recruitment.JobPosition;
import com.internlink.core.infrastructure.integration.ai.AiServiceClient;
import com.internlink.core.infrastructure.persistence.jpa.*;
import com.internlink.core.shared.enums.AiRunStatus;
import com.internlink.core.shared.enums.AiRunType;
import com.internlink.core.shared.enums.JobStatus;
import com.internlink.core.shared.enums.UserRole;
import com.internlink.core.shared.exception.BadRequestException;
import com.internlink.core.shared.security.SecurityGuard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * M5: lời gọi AI (tới 20s) không được nằm trong transaction, nếu không mỗi request giữ một kết nối
 * Hikari suốt thời gian chờ. Phần đọc trước và phần ghi sau thì phải nằm trong transaction.
 */
class AiCallsOutsideTransactionTest {

    private final JpaUserRepository users = mock(JpaUserRepository.class);
    private final JpaAiRunRepository runs = mock(JpaAiRunRepository.class);
    private final JpaJobPositionRepository jobs = mock(JpaJobPositionRepository.class);
    private final JpaJobSkillRepository jobSkills = mock(JpaJobSkillRepository.class);
    private final JpaStudentSkillRepository studentSkills = mock(JpaStudentSkillRepository.class);
    private final AiServiceClient ai = mock(AiServiceClient.class);
    private final EmbeddingPreparationService embeddings = mock(EmbeddingPreparationService.class);
    private final RecommendationCandidateService candidates = mock(RecommendationCandidateService.class);
    private final RecommendationEligibilityService eligibility = mock(RecommendationEligibilityService.class);
    private final DirectAiTransactions tx = new DirectAiTransactions();

    private final AiCvProcessingHandler cvHandler = new AiCvProcessingHandler(users,
        mock(JpaDocumentRepository.class), runs, mock(JpaSkillTaxonomyRepository.class), studentSkills,
        ai, new AiMatchingMapper(), mock(SecurityGuard.class), tx);
    private final AiMatchScoringHandler scoring = new AiMatchScoringHandler(jobs, jobSkills, studentSkills,
        mock(JpaStudentProfileRepository.class), ai, embeddings, new AiMatchingMapper(), candidates, eligibility, tx);

    private final UUID studentId = UUID.randomUUID();

    private <T> Answer<T> outsideTransaction(T value) {
        return call -> {
            assertThat(tx.active()).as("gọi AI khi đang giữ transaction").isFalse();
            return value;
        };
    }

    @BeforeEach
    void setUp() {
        User student = User.builder().role(UserRole.STUDENT).build();
        student.setId(studentId);
        when(users.findById(studentId)).thenReturn(Optional.of(student));
        when(runs.save(any())).thenAnswer(call -> {
            assertThat(tx.active()).as("ghi ai_runs ngoài transaction").isTrue();
            AiRun run = call.getArgument(0);
            if (run.getId() == null) run.setId(UUID.randomUUID());
            return run;
        });
        when(embeddings.prepare(any())).thenAnswer(outsideTransaction(Map.of()));
    }

    private JobPosition approvedJob(String title, String company) {
        JobPosition job = JobPosition.builder().title(title).status(JobStatus.APPROVED).description("Java")
            .company(Company.builder().companyName(company).build()).build();
        job.setId(UUID.randomUUID());
        return job;
    }

    @Test
    void cvExtractionCallsAiOutsideTransactionAndSavesRunInside() {
        when(ai.extractSkills("Java Spring")).thenAnswer(outsideTransaction(Map.of("status", "FAILED")));

        var result = cvHandler.processCvSkills(studentId, null, "Java Spring", Map.of());

        assertThat(result.run().getStatus()).isEqualTo(AiRunStatus.FAILED);
        verify(runs).save(any());
    }

    @Test
    void singleJobScoreReadsSnapshotThenScoresOutsideTransaction() {
        JobPosition job = approvedJob("Backend Intern", "InternLink Co");
        when(jobs.findById(job.getId())).thenReturn(Optional.of(job));
        when(eligibility.evaluateJobEligibility(eq(studentId), eq(job), any())).thenReturn(EligibilityResult.eligible());
        when(ai.rankJobs(any(), any())).thenAnswer(outsideTransaction(List.of(Map.of(
            "job_id", job.getId().toString(), "match_score", 80.0, "score_available", true))));

        var response = scoring.calculateMatchScoreForJob(studentId, job.getId());

        // Tên công ty lấy từ bản chụp đọc trong tx, không lazy-load sau khi tx đã đóng.
        assertThat(response.getCompanyName()).isEqualTo("InternLink Co");
        assertThat(response.getScoreLabel()).isEqualTo("Cao");
    }

    @Test
    void recommendationsRankOutsideTransaction() {
        UUID termId = UUID.randomUUID();
        JobPosition job = approvedJob("Frontend Intern", "Acme");
        when(candidates.findEligibleCandidateJobs(studentId, termId)).thenReturn(List.of(job));
        when(ai.rankJobs(any(), any())).thenAnswer(outsideTransaction(List.of(Map.of(
            "job_id", job.getId().toString(), "match_score", 30.0, "score_available", true))));

        var responses = scoring.recommendJobsForStudent(studentId, termId);

        assertThat(responses).singleElement().extracting(r -> r.getCompanyName()).isEqualTo("Acme");
    }

    @Test
    void concurrentRetryDetectedAfterAiCallIsRejected() {
        UUID originalId = UUID.randomUUID();
        User student = users.findById(studentId).orElseThrow();
        AiRun original = AiRun.builder().id(originalId).student(student).runType(AiRunType.CV_EXTRACTION)
            .status(AiRunStatus.FAILED).inputSnapshot(new HashMap<>()).build();
        when(runs.findForRetryById(originalId)).thenReturn(Optional.of(original));
        // Trong lúc chờ AI, một admin khác đã xử lý lại xong lượt này.
        when(ai.extractSkills("Java")).thenAnswer(call -> {
            assertThat(tx.active()).isFalse();
            original.setInputSnapshot(Map.of("retry_run_id", "lượt-của-admin-khác"));
            return Map.of("status", "FAILED");
        });

        assertThatThrownBy(() -> cvHandler.reprocessFailedCvRun(originalId, "Java"))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("đã được xử lý lại");
        // Ném lỗi bên trong tx ghi → lượt mới bị rollback, lượt gốc giữ nguyên liên kết của admin kia.
        assertThat(original.getInputSnapshot()).containsEntry("retry_run_id", "lượt-của-admin-khác");
    }
}
