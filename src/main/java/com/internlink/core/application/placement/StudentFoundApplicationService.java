package com.internlink.core.application.placement;

import com.internlink.core.shared.security.DepartmentScope;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.organization.InternshipTerm;
import com.internlink.core.domain.organization.StudentRoster;
import com.internlink.core.domain.placement.*;
import com.internlink.core.domain.recruitment.JobPosition;
import com.internlink.core.domain.system.Document;
import com.internlink.core.infrastructure.persistence.jpa.*;
import com.internlink.core.presentation.placement.dto.request.AcceptanceFormDetails;
import com.internlink.core.presentation.placement.dto.request.StudentFoundRequest;
import com.internlink.core.presentation.placement.dto.response.StudentFoundResponse;
import com.internlink.core.shared.enums.*;
import com.internlink.core.shared.exception.*;
import com.internlink.core.shared.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Phía sinh viên của Phiếu tiếp nhận: điền Form, đính kèm bản scan, nộp và theo dõi. */
@Service @RequiredArgsConstructor
public class StudentFoundApplicationService {
    private final JpaStudentFoundApplicationRepository applications;
    private final JpaInternshipPlacementRepository placements;
    private final JpaStudentRosterRepository rosters;
    private final JpaInternshipTermRepository terms;
    private final JpaDocumentRepository documents;
    private final JpaLearningAgreementRepository agreements;
    private final JpaJobPositionRepository jobs;
    private final AcceptanceFormLookup lookup;
    private final AcceptanceFormMapper mapper;
    private final AcceptanceFormNotifier notifier;
    private final AcceptanceFormDeadline deadline;

    @Transactional
    public StudentFoundResponse create(StudentFoundRequest request) {
        var student = lookup.actor();
        ResourceAuthorization.require(student.getRole() == UserRole.STUDENT);
        var term = terms.findById(request.termId())
            .orElseThrow(() -> new ResourceNotFoundException("InternshipTerm", "id", request.termId()));
        TermGuard.requireNotClosed(term);
        var agreement = request.agreementId() == null ? null : requireUsableAgreement(request.agreementId(), student, term);
        if (agreement == null && term.getStatus() != TermStatus.REGISTRATION_OPEN
                && term.getStatus() != TermStatus.APPLICATION_OPEN && term.getStatus() != TermStatus.ACTIVE)
            throw new BadRequestException("Kỳ thực tập chưa mở hoặc đã đóng đăng ký nơi tự tìm");
        var roster = requireRoster(term, student);
        requireNoLivePlacement(term, student);
        requireValidPeriod(request, term, roster);
        var app = StudentFoundApplication.builder().term(term).student(student)
            .source(agreement != null ? AcceptanceFormSource.SYSTEM_OFFER : AcceptanceFormSource.SELF_FOUND)
            .agreement(agreement).status(AcceptanceFormStatus.DRAFT).build();
        app.setSourceJob(resolveSourceJob(request));
        applyForm(app, request);
        app.setReplacesApplication(supersedePreviousForm(term, student));
        return mapper.toResponse(applications.save(app));
    }

    /** Lần thực tập đã chấm dứt hoặc chuyển đơn vị không chặn SV nộp phiếu thay thế. */
    private void requireNoLivePlacement(InternshipTerm term, User student) {
        boolean live = placements.findByTermIdAndStudentId(term.getId(), student.getId()).stream()
            .anyMatch(p -> p.getStatus() != PlacementStatus.TERMINATED && p.getStatus() != PlacementStatus.TRANSFERRED);
        if (live) throw new BadRequestException("Sinh viên đang có lần thực tập trong kỳ");
    }

    /**
     * Mỗi kỳ SV chỉ có một phiếu hiệu lực. Phiếu bị Khoa từ chối được thay bằng phiếu mới
     * (có thể đổi nguồn: tự tìm ↔ thỏa thuận trong hệ thống); phiếu đang xử lý thì phải sửa chính nó.
     * Trả về phiếu bị thay (hoặc phiếu đã bị thay gần nhất sau khi chấm dứt/chuyển đơn vị) để lưu vết.
     */
    private StudentFoundApplication supersedePreviousForm(InternshipTerm term, User student) {
        var current = applications.findByTermIdAndStudentIdAndSupersededAtIsNull(term.getId(), student.getId());
        if (current.isEmpty())
            return applications.findFirstByTermIdAndStudentIdAndSupersededAtIsNotNullOrderBySupersededAtDesc(
                term.getId(), student.getId()).orElse(null);
        var previous = current.get();
        if (!AcceptanceFormStatus.REJECTED.equals(previous.getStatus()))
            throw new BadRequestException("Sinh viên đã có Phiếu tiếp nhận trong kỳ, hãy chỉnh sửa phiếu hiện có");
        previous.setSupersededAt(OffsetDateTime.now());
        // Flush trước khi chèn phiếu mới để không vướng unique index (term, student) WHERE superseded_at IS NULL.
        applications.saveAndFlush(previous);
        return previous;
    }

    @Transactional
    public StudentFoundResponse update(UUID id, StudentFoundRequest request) {
        var app = lookup.get(id);
        TermGuard.requireNotClosed(app.getTerm());
        ResourceAuthorization.require(lookup.actor().getId().equals(app.getStudent().getId()));
        requireNotSuperseded(app);
        if (!AcceptanceFormStatus.EDITABLE.contains(app.getStatus()))
            throw new BadRequestException("Phiếu đã nộp hoặc đã duyệt, không thể sửa");
        UUID currentAgreement = app.getAgreement() != null ? app.getAgreement().getId() : null;
        if (!app.getTerm().getId().equals(request.termId()) || !Objects.equals(currentAgreement, request.agreementId()))
            throw new BadRequestException("Không thể đổi kỳ hoặc nguồn của Phiếu tiếp nhận");
        requireValidPeriod(request, app.getTerm(), requireRoster(app.getTerm(), app.getStudent()));
        app.setSourceJob(resolveSourceJob(request));
        applyForm(app, request);
        app.setStatus(AcceptanceFormStatus.DRAFT);
        app.setAcceptanceDocument(null);
        app.setReviewNote(null);
        return mapper.toResponse(applications.save(app));
    }

    @Transactional
    public StudentFoundResponse submit(UUID id, UUID documentId) {
        var app = lookup.get(id);
        TermGuard.requireNotClosed(app.getTerm());
        ResourceAuthorization.require(lookup.actor().getId().equals(app.getStudent().getId()));
        requireNotSuperseded(app);
        if (!AcceptanceFormStatus.DRAFT.equals(app.getStatus()) && !AcceptanceFormStatus.REVISION_REQUIRED.equals(app.getStatus()))
            throw new BadRequestException("Phiếu không ở trạng thái được nộp");
        Document document = documents.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        if (document.getContextType() != ContextType.SELF_FOUND || !document.getContextId().equals(id)
            || document.getDocumentType() != DocumentType.ACCEPTANCE_LETTER
            || !document.getOwner().getId().equals(app.getStudent().getId()) || !"ACTIVE".equals(document.getStatus()))
            throw new BadRequestException("Bản scan Phiếu tiếp nhận phải là tài liệu hợp lệ của phiếu này");
        if (app.getSubmittedAt() == null) markFirstSubmission(app);
        app.setAcceptanceDocument(document);
        app.setStatus(AcceptanceFormStatus.SUBMITTED);
        app.setReviewNote(null);
        app.setReceivedAt(null);
        app.setReceivedBy(null);
        var saved = applications.save(app);
        notifier.submitted(saved);
        return mapper.toResponse(saved);
    }

    private static void requireNotSuperseded(StudentFoundApplication app) {
        if (app.isSuperseded()) throw new BadRequestException("Phiếu này đã được thay bằng phiếu mới");
    }

    /** Chỉ lần nộp đầu so với hạn; nộp lại sau khi bị yêu cầu bổ sung không bị tính trễ hay khóa. */
    private void markFirstSubmission(StudentFoundApplication app) {
        var now = OffsetDateTime.now();
        var roster = rosters.findByTermIdAndClaimedUserId(app.getTerm().getId(), app.getStudent().getId()).orElse(null);
        var decision = deadline.check(app.getTerm(), roster != null ? roster.getInternshipCredits() : null, now);
        if (decision.outcome() == AcceptanceFormDeadline.Outcome.LOCKED)
            throw new BadRequestException("Đã quá hạn nộp Phiếu tiếp nhận (" + decision.dueDay()
                + ") và Văn phòng Trường không nhận nộp trễ. Vui lòng liên hệ Văn phòng Trường.");
        app.setSubmittedAt(now);
        app.setSubmittedLate(decision.outcome() == AcceptanceFormDeadline.Outcome.LATE);
    }

    @Transactional(readOnly = true)
    public List<StudentFoundResponse> mine() {
        return applications.findByStudentId(lookup.actor().getId()).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentFoundResponse byId(UUID id) {
        var app = lookup.get(id);
        var user = lookup.actor();
        ResourceAuthorization.require(user.getId().equals(app.getStudent().getId())
            || ResourceAuthorization.actsForSchool(user)
            || ResourceAuthorization.managesDepartment(user, DepartmentScope.idOf(app))
            || user.getRole() == UserRole.LECTURER && isSupervisedBy(app, user));
        return mapper.toResponse(app);
    }

    private boolean isSupervisedBy(StudentFoundApplication app, User lecturer) {
        var placement = app.getAgreement() != null
            ? placements.findByAgreementId(app.getAgreement().getId())
            : placements.findByStudentFoundApplicationId(app.getId());
        return placement.map(p -> p.getLecturer() != null && p.getLecturer().getId().equals(lecturer.getId())).orElse(false);
    }

    private LearningAgreement requireUsableAgreement(UUID agreementId, User student, InternshipTerm term) {
        var agreement = agreements.findById(agreementId)
            .orElseThrow(() -> new ResourceNotFoundException("LearningAgreement", "id", agreementId));
        ResourceAuthorization.require(agreement.getStudent().getId().equals(student.getId()));
        if (agreement.getStatus() != AgreementStatus.APPROVED)
            throw new BadRequestException("Thỏa thuận 3 bên phải được ký đủ trước khi nộp Phiếu tiếp nhận");
        var job = agreement.getOffer() != null && agreement.getOffer().getApplication() != null
            ? agreement.getOffer().getApplication().getJob() : null;
        if (job == null || job.getTerm() == null || !job.getTerm().getId().equals(term.getId()))
            throw new BadRequestException("Thỏa thuận không thuộc kỳ thực tập đã chọn");
        if (applications.findByAgreementId(agreementId).isPresent())
            throw new BadRequestException("Thỏa thuận này đã có Phiếu tiếp nhận");
        return agreement;
    }

    /** Tin nguồn chỉ dành cho nơi tự tìm, và phải là tin EXTERNAL đã công bố. */
    private JobPosition resolveSourceJob(StudentFoundRequest request) {
        if (request.sourceJobId() == null) return null;
        if (request.agreementId() != null)
            throw new BadRequestException("Phiếu từ thỏa thuận trong hệ thống không gắn tin ứng tuyển ngoài");
        var job = jobs.findById(request.sourceJobId())
            .orElseThrow(() -> new ResourceNotFoundException("JobPosition", "id", request.sourceJobId()));
        if (!job.isExternalApply() || (job.getStatus() != JobStatus.APPROVED && job.getStatus() != JobStatus.CLOSED))
            throw new BadRequestException("Tin nguồn phải là tin ứng tuyển ngoài hệ thống đã được công bố");
        return job;
    }

    private StudentRoster requireRoster(InternshipTerm term, User student) {
        var roster = rosters.findByTermIdAndClaimedUserId(term.getId(), student.getId())
            .orElseThrow(() -> new BadRequestException("Sinh viên chưa có tên trong danh sách học phần thực tập của kỳ"));
        if (roster.getInternshipCourseCode() == null || roster.getInternshipCourseCode().isBlank())
            throw new BadRequestException("Danh sách sinh viên chưa có mã học phần thực tập");
        return roster;
    }

    private static void requireValidPeriod(StudentFoundRequest request, InternshipTerm term, StudentRoster roster) {
        if (request.startDate().isAfter(request.endDate()) || request.startDate().isBefore(term.getStartDate())
            || request.endDate().isAfter(term.getEndDate()))
            throw new BadRequestException("Thời gian thực tập không nằm trong kỳ");
        InternshipDurationRule.requireDuration(request.startDate(), request.endDate(), roster.getInternshipCredits());
    }

    private static void applyForm(StudentFoundApplication app, StudentFoundRequest request) {
        app.setHostName(request.hostName().trim());
        app.setHostAddress(request.hostAddress().trim());
        app.setContactName(request.contactName().trim());
        app.setContactEmail(request.contactEmail().trim());
        app.setWorkDescription(request.workDescription().trim());
        app.setStartDate(request.startDate());
        app.setEndDate(request.endDate());
        applyDetails(app, request.details());
    }

    /** Field bổ sung theo Google Form; số buổi/tuần nếu có phải đạt mức tối thiểu của Khoa. */
    private static void applyDetails(StudentFoundApplication app, AcceptanceFormDetails d) {
        if (d == null) return;
        if (d.sessionsPerWeek() != null && d.sessionsPerWeek() < AcceptanceFormDetails.MIN_SESSIONS_PER_WEEK)
            throw new BadRequestException("Thời gian làm việc tại đơn vị phải từ "
                + AcceptanceFormDetails.MIN_SESSIONS_PER_WEEK + " buổi/tuần trở lên");
        app.setHostProvince(blankToNull(d.hostProvince()));
        app.setHostPhone(blankToNull(d.hostPhone()));
        app.setContactPhone(blankToNull(d.contactPhone()));
        app.setSessionsPerWeek(d.sessionsPerWeek());
        app.setHasWorkspace(d.hasWorkspace());
        app.setHasComputer(d.hasComputer());
        List<String> plan = d.weeklyPlan() == null ? List.of()
            : d.weeklyPlan().stream().map(w -> w == null ? "" : w.trim()).toList();
        int end = plan.size();
        while (end > 0 && plan.get(end - 1).isEmpty()) end--; // bỏ dòng trống ở cuối, giữ thứ tự tuần
        app.setWeeklyPlan(new ArrayList<>(plan.subList(0, end)));
        app.setOtherSupport(blankToNull(d.otherSupport()));
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}
