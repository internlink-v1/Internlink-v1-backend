package com.internlink.core.presentation.recruitment.controller;

import com.internlink.core.application.idempotency.IdempotencyService;
import com.internlink.core.application.recruitment.JobApplicationService;
import com.internlink.core.infrastructure.security.CustomUserDetail;
import com.internlink.core.presentation.recruitment.dto.request.JobApplicationRequest;
import com.internlink.core.presentation.recruitment.dto.request.RecordInterviewResultRequest;
import com.internlink.core.presentation.recruitment.dto.request.ScheduleInterviewRequest;
import com.internlink.core.presentation.recruitment.dto.response.JobApplicationResponse;
import com.internlink.core.shared.api.ApiResponse;
import com.internlink.core.shared.api.PageParam;
import com.internlink.core.shared.api.PageResponse;
import com.internlink.core.shared.enums.ApplicationStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    static final String APPLY_SCOPE = "job-application:create";

    private final JobApplicationService applicationService;
    private final IdempotencyService idempotency;

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<JobApplicationResponse>>> getMyApplications(
        @AuthenticationPrincipal CustomUserDetail userDetail
    ) {
        List<JobApplicationResponse> applications = applicationService.getApplicationsByStudent(userDetail.getId());
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    @GetMapping("/my-applications/page")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<JobApplicationResponse>>> getMyApplicationsPage(
        @AuthenticationPrincipal CustomUserDetail userDetail,
        @ModelAttribute PageParam pageParam
    ) {
        PageResponse<JobApplicationResponse> response = applicationService.getApplicationsByStudentPage(userDetail.getId(), pageParam);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('COMPANY_REP', 'ADMIN', 'FACULTY_ADMIN')")
    public ResponseEntity<ApiResponse<List<JobApplicationResponse>>> getApplicationsByJob(
        @PathVariable UUID jobId
    ) {
        List<JobApplicationResponse> applications = applicationService.getApplicationsByJob(jobId);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    @GetMapping("/job/{jobId}/page")
    @PreAuthorize("hasAnyRole('COMPANY_REP', 'ADMIN', 'FACULTY_ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<JobApplicationResponse>>> getApplicationsByJobPage(
        @PathVariable UUID jobId,
        @ModelAttribute PageParam pageParam
    ) {
        PageResponse<JobApplicationResponse> response = applicationService.getApplicationsByJobPage(jobId, pageParam);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/company/mine")
    @PreAuthorize("hasRole('COMPANY_REP')")
    public ResponseEntity<ApiResponse<List<JobApplicationResponse>>> getMyCompanyApplications() {
        return ResponseEntity.ok(ApiResponse.success(applicationService.getApplicationsForMyCompany()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'COMPANY_REP', 'ADMIN', 'FACULTY_ADMIN')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> getApplicationById(
        @PathVariable UUID id
    ) {
        JobApplicationResponse application = applicationService.getApplicationById(id);
        return ResponseEntity.ok(ApiResponse.success(application));
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> applyJob(
        @AuthenticationPrincipal CustomUserDetail userDetail,
        @RequestHeader(name = IdempotencyService.HEADER, required = false) String idempotencyKey,
        @Valid @RequestBody JobApplicationRequest request
    ) {
        // Bấm đúp / mạng chập chờn / client retry với cùng Idempotency-Key → trả lại đơn đã tạo, không tạo mới.
        JobApplicationResponse[] created = new JobApplicationResponse[1];
        IdempotencyService.Outcome outcome = idempotency.execute(
            userDetail.getId(), APPLY_SCOPE, idempotencyKey, fingerprint(request),
            () -> {
                created[0] = applicationService.applyJob(userDetail.getId(), request);
                return created[0].getId();
            });
        JobApplicationResponse response = outcome.replayed()
            ? applicationService.getApplicationById(outcome.resourceId())
            : created[0];
        return ResponseEntity.status(HttpStatus.CREATED)
            .header(IdempotencyService.REPLAYED_HEADER, String.valueOf(outcome.replayed()))
            .body(ApiResponse.success("Nộp hồ sơ ứng tuyển thành công", response));
    }

    private static String fingerprint(JobApplicationRequest request) {
        return request.getJobId() + "|" + request.getSubmittedCvDocumentId() + "|"
            + (request.getCoverLetter() == null ? "" : request.getCoverLetter());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('COMPANY_REP', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> updateStatus(
        @PathVariable UUID id,
        @RequestParam ApplicationStatus status
    ) {
        JobApplicationResponse response = applicationService.updateApplicationStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái đơn ứng tuyển thành công", response));
    }

    @PostMapping("/{id}/interview")
    @PreAuthorize("hasAnyRole('COMPANY_REP', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> scheduleInterview(
        @PathVariable UUID id,
        @Valid @RequestBody ScheduleInterviewRequest request
    ) {
        JobApplicationResponse response = applicationService.scheduleInterview(id, request);
        return ResponseEntity.ok(ApiResponse.success("Lên lịch phỏng vấn thành công", response));
    }

    @PatchMapping("/{id}/interview/{roundNumber}/result")
    @PreAuthorize("hasAnyRole('COMPANY_REP', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> recordInterviewResult(
        @PathVariable UUID id,
        @PathVariable int roundNumber,
        @Valid @RequestBody RecordInterviewResultRequest request
    ) {
        JobApplicationResponse response = applicationService.recordInterviewResult(id, roundNumber, request);
        return ResponseEntity.ok(ApiResponse.success("Ghi nhận kết quả phỏng vấn thành công", response));
    }

    @PatchMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> withdraw(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(applicationService.withdrawApplication(id)));
    }
}
