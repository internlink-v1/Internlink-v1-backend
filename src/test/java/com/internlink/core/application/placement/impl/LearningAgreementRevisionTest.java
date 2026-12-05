package com.internlink.core.application.placement.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.internlink.core.application.placement.PlacementEligibilityService;
import com.internlink.core.application.system.AuditLogService;
import com.internlink.core.application.system.NotificationService;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.company.Company;
import com.internlink.core.domain.organization.Department;
import com.internlink.core.domain.organization.InternshipTerm;
import com.internlink.core.domain.placement.LearningAgreement;
import com.internlink.core.domain.recruitment.JobApplication;
import com.internlink.core.domain.recruitment.JobPosition;
import com.internlink.core.domain.recruitment.PlacementOffer;
import com.internlink.core.infrastructure.persistence.jpa.*;
import com.internlink.core.infrastructure.security.CustomUserDetail;
import com.internlink.core.presentation.placement.dto.request.AgreementUpdateRequest;
import com.internlink.core.shared.enums.*;
import com.internlink.core.shared.exception.BadRequestException;
import com.internlink.core.shared.exception.ForbiddenException;
import com.internlink.core.shared.security.SecurityGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** H6: Khoa yêu cầu chỉnh sửa / hủy thỏa thuận 3 bên và SV sửa nội dung để các bên ký lại. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LearningAgreementRevisionTest {

    @Mock JpaLearningAgreementRepository agreementRepository;
    @Mock JpaPlacementOfferRepository offerRepository;
    @Mock JpaUserRepository userRepository;
    @Mock JpaStudentProfileRepository studentProfileRepository;
    @Mock JpaInternshipPlacementRepository placementRepository;
    @Mock SecurityGuard securityGuard;
    @Mock AuditLogService auditLogService;
    @Mock NotificationService notificationService;

    LearningAgreementServiceImpl service;
    Department department;
    Company company;
    User student;
    User facultyAdmin;
    User companyRep;
    LearningAgreement agreement;

    @BeforeEach
    void setUp() {
        service = new LearningAgreementServiceImpl(agreementRepository, offerRepository, userRepository,
            studentProfileRepository, new PlacementEligibilityService(placementRepository, null, null),
            securityGuard, auditLogService, notificationService);

        department = Department.builder().code("CICT").name("CNTT").build();
        department.setId(UUID.randomUUID());
        company = Company.builder().companyName("Acme").build();
        company.setId(UUID.randomUUID());
        student = user(UserRole.STUDENT, department);
        facultyAdmin = user(UserRole.FACULTY_ADMIN, department);
        companyRep = user(UserRole.COMPANY_REP, null);
        companyRep.setCompany(company);

        InternshipTerm term = InternshipTerm.builder().code("T1").termName("HK1").status(TermStatus.APPLICATION_OPEN).build();
        term.setId(UUID.randomUUID());
        JobPosition job = JobPosition.builder().company(company).term(term).title("Intern").build();
        job.setId(UUID.randomUUID());
        JobApplication application = JobApplication.builder().job(job).student(student).build();
        application.setId(UUID.randomUUID());
        PlacementOffer offer = PlacementOffer.builder().application(application).status(OfferStatus.ACCEPTED).build();
        offer.setId(UUID.randomUUID());

        agreement = LearningAgreement.builder().offer(offer).student(student).company(company).department(department)
            .targetCredits(3).learningObjectives("Mục tiêu cũ").status(AgreementStatus.PENDING_SIGNATURES)
            .studentSignature(Map.of("signed", true)).companySignature(Map.of("signed", true)).build();
        agreement.setId(UUID.randomUUID());

        when(agreementRepository.findById(agreement.getId())).thenReturn(Optional.of(agreement));
        when(agreementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.findByCompanyIdAndRole(company.getId(), UserRole.COMPANY_REP)).thenReturn(List.of(companyRep));
        when(userRepository.findByDepartmentIdAndRole(department.getId(), UserRole.FACULTY_ADMIN)).thenReturn(List.of(facultyAdmin));
    }

    @Test
    void revisionRequestNeedsReasonClearsSignaturesAndNotifiesStudentAndCompany() {
        actAs(facultyAdmin);

        var response = service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.REVISION_REQUESTED, "  Sai số tín chỉ ");

        assertThat(response.getStatus()).isEqualTo(AgreementStatus.REVISION_REQUESTED);
        assertThat(response.getRevisionNote()).isEqualTo("Sai số tín chỉ");
        assertThat(agreement.getStudentSignature()).isNull();
        assertThat(agreement.getCompanySignature()).isNull();
        assertThat(agreement.getFacultySignature()).isNull();
        assertThat(agreement.getAmendments()).singleElement()
            .satisfies(entry -> {
                assertThat(entry.get("type")).isEqualTo("REVISION_REQUESTED");
                assertThat(entry.get("reason")).isEqualTo("Sai số tín chỉ");
                assertThat(entry.get("actorRole")).isEqualTo("FACULTY_ADMIN");
            });
        verify(notificationService).sendNotification(eq(student.getId()), eq("AGREEMENT_REVISION"), anyString(), anyString(), anyString());
        verify(notificationService).sendNotification(eq(companyRep.getId()), eq("AGREEMENT_REVISION"), anyString(), anyString(), anyString());
    }

    @Test
    void reviewWithoutReasonIsRejected() {
        actAs(facultyAdmin);

        for (String blank : new String[] {null, "", "   "}) {
            assertThatThrownBy(() -> service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.CANCELLED, blank))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("lý do");
        }
        assertThat(agreement.getStatus()).isEqualTo(AgreementStatus.PENDING_SIGNATURES);
        verify(agreementRepository, never()).save(any());
    }

    @Test
    void approvedOrCancelledAgreementCannotBeReviewed() {
        actAs(facultyAdmin);
        for (AgreementStatus closed : List.of(AgreementStatus.APPROVED, AgreementStatus.CANCELLED)) {
            agreement.setStatus(closed);
            assertThatThrownBy(() -> service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.REVISION_REQUESTED, "Lý do"))
                .isInstanceOf(BadRequestException.class);
            assertThatThrownBy(() -> service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.CANCELLED, "Lý do"))
                .isInstanceOf(BadRequestException.class);
            assertThat(agreement.getStatus()).isEqualTo(closed);
        }
    }

    @Test
    void agreementWaitingForStudentCanBeCancelledButNotReturnedAgain() {
        agreement.setStatus(AgreementStatus.REVISION_REQUESTED);
        actAs(facultyAdmin);

        assertThatThrownBy(() -> service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.REVISION_REQUESTED, "Lần nữa"))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("chờ sinh viên");

        var response = service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.CANCELLED, "SV không phản hồi");
        assertThat(response.getStatus()).isEqualTo(AgreementStatus.CANCELLED);
        verify(notificationService).sendNotification(eq(student.getId()), eq("AGREEMENT_CANCELLED"), anyString(), anyString(), anyString());
    }

    @Test
    void facultyOfAnotherDepartmentCannotReview() {
        Department other = Department.builder().code("KT").name("Kinh tế").build();
        other.setId(UUID.randomUUID());
        actAs(user(UserRole.FACULTY_ADMIN, other));

        assertThatThrownBy(() -> service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.CANCELLED, "Lý do"))
            .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void signingIsBlockedWhileRevisionIsRequested() {
        agreement.setStatus(AgreementStatus.REVISION_REQUESTED);
        agreement.setCompanySignature(null);
        actAs(companyRep);

        assertThatThrownBy(() -> service.signAgreement(agreement.getId(), "COMPANY_REP", Map.of("signed", true)))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("yêu cầu chỉnh sửa");
        assertThat(agreement.getCompanySignature()).isNull();
    }

    @Test
    void studentUpdateAfterRevisionResetsToDraftRecordsChangesAndNotifiesSigners() {
        actAs(facultyAdmin);
        service.reviewAgreementByFaculty(agreement.getId(), AgreementStatus.REVISION_REQUESTED, "Sai số tín chỉ");
        actAs(student);

        var response = service.updateAgreement(agreement.getId(), new AgreementUpdateRequest(4, " Mục tiêu mới "));

        assertThat(response.getStatus()).isEqualTo(AgreementStatus.DRAFT);
        assertThat(response.getRevisionNote()).isNull();
        assertThat(agreement.getTargetCredits()).isEqualTo(4);
        assertThat(agreement.getLearningObjectives()).isEqualTo("Mục tiêu mới");
        assertThat(agreement.getAmendments()).hasSize(2);
        var update = agreement.getAmendments().get(1);
        assertThat(update.get("type")).isEqualTo("STUDENT_UPDATED");
        @SuppressWarnings("unchecked")
        var changes = (Map<String, Object>) update.get("changes");
        assertThat(changes).containsOnlyKeys("targetCredits", "learningObjectives");
        verify(notificationService).sendNotification(eq(companyRep.getId()), eq("AGREEMENT_UPDATED"), anyString(), anyString(), anyString());
        verify(notificationService).sendNotification(eq(facultyAdmin.getId()), eq("AGREEMENT_UPDATED"), anyString(), anyString(), anyString());

        // Sau khi sửa, các bên ký lại từ đầu.
        actAs(student);
        assertThat(service.signAgreement(agreement.getId(), "STUDENT", Map.of("signed", true)).getStatus())
            .isEqualTo(AgreementStatus.PENDING_SIGNATURES);
    }

    @Test
    void updateWithoutChangesAfterRevisionIsRejected() {
        agreement.setStatus(AgreementStatus.REVISION_REQUESTED);
        actAs(student);

        assertThatThrownBy(() -> service.updateAgreement(agreement.getId(), new AgreementUpdateRequest(3, "Mục tiêu cũ")))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("chưa thay đổi");
    }

    @Test
    void studentCannotEditAgreementWhileOthersAreSigningOrAfterApproval() {
        actAs(student);
        for (AgreementStatus locked : List.of(AgreementStatus.PENDING_SIGNATURES, AgreementStatus.APPROVED, AgreementStatus.CANCELLED)) {
            agreement.setStatus(locked);
            assertThatThrownBy(() -> service.updateAgreement(agreement.getId(), new AgreementUpdateRequest(4, "Mới")))
                .isInstanceOf(BadRequestException.class);
        }
    }

    @Test
    void anotherStudentCannotEditTheAgreement() {
        agreement.setStatus(AgreementStatus.REVISION_REQUESTED);
        actAs(user(UserRole.STUDENT, department));

        assertThatThrownBy(() -> service.updateAgreement(agreement.getId(), new AgreementUpdateRequest(4, "Mới")))
            .isInstanceOf(ForbiddenException.class);
    }

    private User user(UserRole role, Department dept) {
        User value = User.builder().email(UUID.randomUUID() + "@example.com").passwordHash("hash")
            .fullName(role.name()).role(role).department(dept).build();
        value.setId(UUID.randomUUID());
        when(userRepository.findById(value.getId())).thenReturn(Optional.of(value));
        return value;
    }

    @Test
    void listLoadsStudentCodesInOneBatchQuery() {
        // L7: danh sách N thỏa thuận chỉ tốn 1 truy vấn hồ sơ SV thay vì N truy vấn findById.
        actAs(companyRep);
        User other = user(UserRole.STUDENT, department);
        LearningAgreement second = LearningAgreement.builder().offer(agreement.getOffer()).student(other)
            .company(company).department(department).status(AgreementStatus.PENDING_SIGNATURES).build();
        second.setId(UUID.randomUUID());
        when(agreementRepository.findByCompanyId(company.getId())).thenReturn(List.of(agreement, second));
        when(studentProfileRepository.findAllById(any())).thenReturn(List.of(
            com.internlink.core.domain.student.StudentProfile.builder().userId(student.getId()).studentCode("B2100001").build()));

        var responses = service.getAgreementsForOwnCompany();

        assertThat(responses).extracting("studentCode").containsExactly("B2100001", null);
        verify(studentProfileRepository, times(1)).findAllById(any());
        verify(studentProfileRepository, never()).findById(any());
    }

    private void actAs(User actor) {
        when(securityGuard.currentUser()).thenReturn(CustomUserDetail.create(actor));
    }
}
