package com.internlink.core.application.analytics.impl;

import com.internlink.core.application.analytics.InternshipAnalyticsService;
import com.internlink.core.application.evaluation.CtuGradingHelper;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.evaluation.FinalResult;
import com.internlink.core.domain.organization.AcademicProgram;
import com.internlink.core.domain.organization.Department;
import com.internlink.core.domain.organization.FacultyLecturerQuota;
import com.internlink.core.domain.organization.InternshipTerm;
import com.internlink.core.domain.organization.StudentRoster;
import com.internlink.core.domain.placement.AcceptanceFormStatus;
import com.internlink.core.domain.placement.InternshipPlacement;
import com.internlink.core.domain.placement.StudentFoundApplication;
import com.internlink.core.domain.recruitment.JobApplication;
import com.internlink.core.domain.recruitment.JobPosition;
import com.internlink.core.domain.recruitment.JobSkill;
import com.internlink.core.domain.recruitment.PlacementOffer;
import com.internlink.core.infrastructure.persistence.jpa.*;
import com.internlink.core.presentation.analytics.dto.response.InternshipAnalyticsResponse;
import com.internlink.core.presentation.analytics.dto.response.InternshipAnalyticsResponse.*;
import com.internlink.core.shared.enums.*;
import com.internlink.core.shared.exception.ResourceNotFoundException;
import com.internlink.core.shared.security.DepartmentScope;
import com.internlink.core.shared.security.SecurityGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InternshipAnalyticsServiceImpl implements InternshipAnalyticsService {

    private static final List<String> GRADE_ORDER = List.of("A", "B+", "B", "C+", "C", "D+", "D", "F");
    private static final Map<String, String> SOURCE_LABELS = Map.of(
        "PARTNER_PORTAL", "Doanh nghiệp đối tác",
        "SELF_FOUND", "SV tự liên hệ",
        "EXTERNAL_POST", "Tin ngoài hệ thống"
    );
    private static final Map<PlacementStatus, String> STATUS_LABELS = Map.of(
        PlacementStatus.ACTIVE, "Đang thực tập",
        PlacementStatus.COMPLETED, "Đã hoàn thành",
        PlacementStatus.PREPARING, "Đang chuẩn bị",
        PlacementStatus.PAUSED, "Tạm dừng",
        PlacementStatus.TERMINATED, "Đã chấm dứt"
    );

    private final SecurityGuard securityGuard;
    private final JpaInternshipTermRepository termRepository;
    private final JpaStudentRosterRepository rosterRepository;
    private final JpaInternshipPlacementRepository placementRepository;
    private final JpaStudentFoundApplicationRepository acceptanceFormRepository;
    private final JpaJobPositionRepository jobPositionRepository;
    private final JpaJobApplicationRepository jobApplicationRepository;
    private final JpaPlacementOfferRepository offerRepository;
    private final JpaJobSkillRepository jobSkillRepository;
    private final JpaFinalResultRepository finalResultRepository;
    private final JpaDepartmentRepository departmentRepository;
    private final JpaAcademicProgramRepository programRepository;
    private final JpaUserRepository userRepository;
    private final JpaFacultyLecturerQuotaRepository quotaRepository;

    @Override
    @Transactional(readOnly = true)
    public InternshipAnalyticsResponse getTermAnalytics(UUID termId) {
        InternshipTerm term = termRepository.findById(termId)
            .orElseThrow(() -> new ResourceNotFoundException("InternshipTerm", "id", termId));

        User actor = userRepository.findById(securityGuard.currentUser().getId()).orElse(null);
        Department scopedDept = actor != null && actor.getRole() == UserRole.FACULTY_ADMIN
            ? actor.getDepartment() : null;
        UUID scopedDeptId = scopedDept != null ? scopedDept.getId() : null;
        boolean schoolWide = scopedDeptId == null;
        String scopeLabel = schoolWide
            ? "Toàn Trường CNTT&TT"
            : scopedDept.getName() + " (" + scopedDept.getCode() + ")";

        List<StudentRoster> rosters = rosterRepository.findByTermId(termId).stream()
            .filter(r -> schoolWide || scopedDeptId.equals(DepartmentScope.idOf(r)))
            .toList();

        List<InternshipPlacement> placements = placementRepository.findByTermId(termId).stream()
            .filter(p -> schoolWide || scopedDeptId.equals(DepartmentScope.idOf(p)))
            .toList();

        List<InternshipPlacement> livePlacements = placements.stream()
            .filter(p -> p.getStatus() != PlacementStatus.TERMINATED)
            .toList();

        List<StudentFoundApplication> acceptanceForms = acceptanceFormRepository.findByTermId(termId).stream()
            .filter(f -> !f.isSuperseded())
            .filter(f -> schoolWide || scopedDeptId.equals(DepartmentScope.idOf(f)))
            .toList();

        int totalStudents = rosters.size();
        int placedStudents = livePlacements.size();
        double placementRate = round1(totalStudents > 0 ? (placedStudents * 100.0 / totalStudents) : 0.0);
        int letterReceivedCount = (int) rosters.stream().filter(StudentRoster::isLetterReceived).count();
        int acceptanceFormsTotal = acceptanceForms.size();
        int acceptanceFormsApproved = (int) acceptanceForms.stream()
            .filter(f -> AcceptanceFormStatus.APPROVED.equals(f.getStatus())
                || AcceptanceFormStatus.PUBLISHED.equals(f.getStatus()))
            .count();

        Set<String> facultyProgramCodes = schoolWide
            ? Set.of()
            : programRepository.findByDepartmentId(scopedDeptId).stream()
                .map(p -> p.getCode().trim().toUpperCase())
                .collect(Collectors.toSet());

        List<JobPosition> allTermJobs = jobPositionRepository.findByTermId(termId);
        List<JobPosition> approvedJobs = allTermJobs.stream()
            .filter(j -> j.getStatus() == JobStatus.APPROVED)
            .filter(j -> schoolWide || jobMatchesFaculty(j, facultyProgramCodes))
            .toList();
        int approvedJobsCount = approvedJobs.size();
        int totalVacancies = approvedJobs.stream()
            .mapToInt(j -> j.getVacancies() != null ? j.getVacancies() : 0)
            .sum();

        List<UUID> jobIds = allTermJobs.stream().map(JobPosition::getId).toList();
        List<JobApplication> applications = (jobIds.isEmpty() ? List.<JobApplication>of() : jobApplicationRepository.findByJobIdIn(jobIds))
            .stream()
            .filter(a -> schoolWide || scopedDeptId.equals(DepartmentScope.idOfStudent(a.getStudent())))
            .toList();

        long appliedCount = applications.size();
        long interviewingCount = applications.stream()
            .filter(a -> a.getStatus() == ApplicationStatus.INTERVIEWING || a.getStatus() == ApplicationStatus.OFFERED)
            .count();
        long offeredCount = applications.stream()
            .filter(a -> a.getStatus() == ApplicationStatus.OFFERED)
            .count();

        double avgOfferDays = computeAverageOfferDays(applications);

        List<UUID> placementIds = placements.stream().map(InternshipPlacement::getId).toList();
        Map<UUID, FinalResult> finalResultByPlacement = placementIds.isEmpty()
            ? Map.of()
            : finalResultRepository.findByPlacementIdIn(placementIds).stream()
                .collect(Collectors.toMap(fr -> fr.getPlacement().getId(), fr -> fr, (a, b) -> a));

        List<FinalResult> publishedResults = finalResultByPlacement.values().stream()
            .filter(fr -> fr.getPublishedAt() != null && fr.getFinalScore() != null)
            .toList();
        int finalizedResultsCount = (int) finalResultByPlacement.values().stream()
            .filter(fr -> fr.getFinalizedAt() != null)
            .count();
        int publishedResultsCount = publishedResults.size();
        int passedCount = (int) publishedResults.stream()
            .filter(fr -> fr.getResultStatus() == ResultStatus.PASSED)
            .count();
        int failedCount = (int) publishedResults.stream()
            .filter(fr -> fr.getResultStatus() == ResultStatus.FAILED)
            .count();
        Double averageFinalScore = publishedResults.isEmpty() ? null : round2(
            publishedResults.stream().mapToDouble(fr -> fr.getFinalScore().doubleValue()).average().orElse(0.0)
        );
        double satisfactionRating = computeSatisfactionRating(finalResultByPlacement.values());

        int activeCompaniesCount = (int) livePlacements.stream()
            .map(p -> companyDisplayName(p))
            .distinct()
            .count();

        return InternshipAnalyticsResponse.builder()
            .termId(term.getId())
            .termName(term.getTermName())
            .scopeLabel(scopeLabel)
            .schoolWide(schoolWide)
            .totalStudents(totalStudents)
            .placedStudents(placedStudents)
            .placementRate(placementRate)
            .averageTimeToOfferDays(avgOfferDays)
            .satisfactionRating(satisfactionRating)
            .letterReceivedCount(letterReceivedCount)
            .acceptanceFormsTotal(acceptanceFormsTotal)
            .acceptanceFormsApproved(acceptanceFormsApproved)
            .activeCompaniesCount(activeCompaniesCount)
            .approvedJobsCount(approvedJobsCount)
            .totalVacancies(totalVacancies)
            .finalizedResultsCount(finalizedResultsCount)
            .publishedResultsCount(publishedResultsCount)
            .passedCount(passedCount)
            .failedCount(failedCount)
            .averageFinalScore(averageFinalScore)
            .funnel(ApplicationFunnel.builder()
                .applied(appliedCount)
                .interviewing(interviewingCount)
                .offered(offeredCount)
                .placed(placedStudents)
                .build())
            .topDemandedSkills(buildTopSkills(approvedJobs))
            .placementSources(buildSourceBreakdown(livePlacements))
            .placementStatuses(buildStatusBreakdown(placements))
            .gradeDistribution(buildGradeDistribution(publishedResults))
            .departmentBreakdown(schoolWide
                ? buildDepartmentBreakdown(rosters, livePlacements, finalResultByPlacement)
                : buildProgramBreakdown(scopedDeptId, rosters, livePlacements, finalResultByPlacement))
            .topCompanies(buildTopCompanies(livePlacements, finalResultByPlacement))
            .lecturerWorkloads(buildLecturerWorkloads(termId, scopedDeptId, livePlacements, finalResultByPlacement))
            .build();
    }

    private boolean jobMatchesFaculty(JobPosition job, Set<String> facultyProgramCodes) {
        List<String> targets = job.getTargetProgramCodes();
        if (targets == null || targets.isEmpty()) return true;
        return targets.stream().filter(Objects::nonNull)
            .map(c -> c.trim().toUpperCase())
            .anyMatch(facultyProgramCodes::contains);
    }

    private double computeAverageOfferDays(List<JobApplication> applications) {
        if (applications.isEmpty()) return 0.0;
        List<UUID> appIds = applications.stream().map(JobApplication::getId).toList();
        List<PlacementOffer> offers = offerRepository.findByApplicationIdIn(appIds);
        List<Double> daysList = new ArrayList<>();
        for (PlacementOffer offer : offers) {
            JobApplication app = offer.getApplication();
            if (app != null && app.getSubmittedAt() != null && offer.getCreatedAt() != null) {
                long hours = Duration.between(app.getSubmittedAt(), offer.getCreatedAt()).toHours();
                daysList.add(Math.max(0.0, hours / 24.0));
            }
        }
        return daysList.isEmpty() ? 0.0 : round1(daysList.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
    }

    private double computeSatisfactionRating(Collection<FinalResult> results) {
        List<Double> mentorScores = results.stream()
            .filter(fr -> fr.getMentorScore() != null)
            .map(fr -> fr.getMentorScore().doubleValue())
            .toList();
        if (mentorScores.isEmpty()) return 0.0;
        double avg10 = mentorScores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return Math.min(5.0, round1(avg10 / 2.0));
    }

    private List<SkillDemandItem> buildTopSkills(List<JobPosition> approvedJobs) {
        List<UUID> jobIds = approvedJobs.stream().map(JobPosition::getId).toList();
        if (jobIds.isEmpty()) return List.of();
        List<JobSkill> jobSkills = jobSkillRepository.findByIdJobIdIn(jobIds);
        Map<String, Long> skillCounts = jobSkills.stream()
            .collect(Collectors.groupingBy(js -> js.getSkill().getSkillName(), Collectors.counting()));
        long total = Math.max(1, approvedJobs.size());
        return skillCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .map(e -> SkillDemandItem.builder()
                .skillName(e.getKey())
                .jobCount(e.getValue())
                .percentage(round1(e.getValue() * 100.0 / total))
                .build())
            .toList();
    }

    private List<StatusCountItem> buildSourceBreakdown(List<InternshipPlacement> livePlacements) {
        long total = livePlacements.size();
        Map<String, Long> counts = livePlacements.stream()
            .collect(Collectors.groupingBy(p -> p.getSource() != null ? p.getSource() : "PARTNER_PORTAL", Collectors.counting()));
        return SOURCE_LABELS.entrySet().stream()
            .map(entry -> {
                long c = counts.getOrDefault(entry.getKey(), 0L);
                return StatusCountItem.builder()
                    .code(entry.getKey())
                    .label(entry.getValue())
                    .count(c)
                    .percentage(total > 0 ? round1(c * 100.0 / total) : 0.0)
                    .build();
            })
            .toList();
    }

    private List<StatusCountItem> buildStatusBreakdown(List<InternshipPlacement> placements) {
        long total = placements.size();
        Map<PlacementStatus, Long> counts = placements.stream()
            .collect(Collectors.groupingBy(InternshipPlacement::getStatus, Collectors.counting()));
        List<PlacementStatus> order = List.of(
            PlacementStatus.ACTIVE, PlacementStatus.COMPLETED, PlacementStatus.PREPARING,
            PlacementStatus.PAUSED, PlacementStatus.TERMINATED
        );
        return order.stream()
            .map(st -> {
                long c = counts.getOrDefault(st, 0L);
                return StatusCountItem.builder()
                    .code(st.name())
                    .label(STATUS_LABELS.getOrDefault(st, st.name()))
                    .count(c)
                    .percentage(total > 0 ? round1(c * 100.0 / total) : 0.0)
                    .build();
            })
            .filter(item -> item.getCount() > 0 || List.of("ACTIVE", "COMPLETED", "PREPARING").contains(item.getCode()))
            .toList();
    }

    private List<StatusCountItem> buildGradeDistribution(List<FinalResult> publishedResults) {
        long total = publishedResults.size();
        Map<String, Long> counts = new LinkedHashMap<>();
        GRADE_ORDER.forEach(g -> counts.put(g, 0L));
        for (FinalResult fr : publishedResults) {
            String letter = CtuGradingHelper.convertFromScale10(fr.getFinalScore()).getLetterGrade();
            counts.merge(letter, 1L, Long::sum);
        }
        return GRADE_ORDER.stream()
            .map(g -> {
                long c = counts.getOrDefault(g, 0L);
                return StatusCountItem.builder()
                    .code(g)
                    .label(g)
                    .count(c)
                    .percentage(total > 0 ? round1(c * 100.0 / total) : 0.0)
                    .build();
            })
            .toList();
    }

    private List<DepartmentStatItem> buildDepartmentBreakdown(
        List<StudentRoster> rosters,
        List<InternshipPlacement> livePlacements,
        Map<UUID, FinalResult> finalResultByPlacement
    ) {
        List<Department> departments = departmentRepository.findAll().stream()
            .sorted(Comparator.comparing(Department::getCode))
            .toList();

        Map<UUID, Integer> rosterCounts = new HashMap<>();
        for (StudentRoster r : rosters) {
            UUID dId = DepartmentScope.idOf(r);
            if (dId != null) rosterCounts.merge(dId, 1, Integer::sum);
        }
        Map<UUID, List<InternshipPlacement>> placementsByDept = new HashMap<>();
        for (InternshipPlacement p : livePlacements) {
            UUID dId = DepartmentScope.idOf(p);
            if (dId != null) placementsByDept.computeIfAbsent(dId, k -> new ArrayList<>()).add(p);
        }

        return departments.stream().map(dept -> {
            int total = rosterCounts.getOrDefault(dept.getId(), 0);
            List<InternshipPlacement> deptPlacements = placementsByDept.getOrDefault(dept.getId(), List.of());
            return toStatItem(dept.getCode(), dept.getName(), total, deptPlacements, finalResultByPlacement);
        }).toList();
    }

    private List<DepartmentStatItem> buildProgramBreakdown(
        UUID scopedDeptId,
        List<StudentRoster> rosters,
        List<InternshipPlacement> livePlacements,
        Map<UUID, FinalResult> finalResultByPlacement
    ) {
        List<AcademicProgram> programs = programRepository.findByDepartmentId(scopedDeptId).stream()
            .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
            .sorted(Comparator.comparing(AcademicProgram::getCode))
            .toList();

        Map<UUID, UUID> userProgram = new HashMap<>();
        Map<UUID, Integer> rosterByProgram = new HashMap<>();
        for (StudentRoster r : rosters) {
            if (r.getProgram() == null) continue;
            UUID progId = r.getProgram().getId();
            rosterByProgram.merge(progId, 1, Integer::sum);
            if (r.getClaimedUser() != null) userProgram.put(r.getClaimedUser().getId(), progId);
        }

        Map<UUID, List<InternshipPlacement>> placementsByProgram = new HashMap<>();
        for (InternshipPlacement p : livePlacements) {
            UUID progId = p.getStudent() != null ? userProgram.get(p.getStudent().getId()) : null;
            if (progId != null) placementsByProgram.computeIfAbsent(progId, k -> new ArrayList<>()).add(p);
        }

        return programs.stream()
            .map(prog -> toStatItem(
                prog.getCode(),
                prog.getName(),
                rosterByProgram.getOrDefault(prog.getId(), 0),
                placementsByProgram.getOrDefault(prog.getId(), List.of()),
                finalResultByPlacement
            ))
            .filter(item -> item.getTotalStudents() > 0 || item.getPlacedStudents() > 0)
            .toList();
    }

    private DepartmentStatItem toStatItem(
        String code,
        String name,
        int total,
        List<InternshipPlacement> deptPlacements,
        Map<UUID, FinalResult> finalResultByPlacement
    ) {
        int placed = deptPlacements.size();
        List<FinalResult> published = deptPlacements.stream()
            .map(p -> finalResultByPlacement.get(p.getId()))
            .filter(fr -> fr != null && fr.getPublishedAt() != null && fr.getFinalScore() != null)
            .toList();
        Double avgScore = published.isEmpty() ? null : round2(
            published.stream().mapToDouble(fr -> fr.getFinalScore().doubleValue()).average().orElse(0.0)
        );
        return DepartmentStatItem.builder()
            .code(code)
            .name(name)
            .totalStudents(total)
            .placedStudents(placed)
            .placementRate(round1(total > 0 ? placed * 100.0 / total : 0.0))
            .publishedResults(published.size())
            .averageScore(avgScore)
            .build();
    }

    private List<CompanyStatItem> buildTopCompanies(
        List<InternshipPlacement> livePlacements,
        Map<UUID, FinalResult> finalResultByPlacement
    ) {
        Map<String, List<InternshipPlacement>> byCompany = livePlacements.stream()
            .collect(Collectors.groupingBy(this::companyDisplayName));

        return byCompany.entrySet().stream()
            .map(entry -> {
                List<InternshipPlacement> list = entry.getValue();
                int completed = (int) list.stream().filter(p -> p.getStatus() == PlacementStatus.COMPLETED).count();
                List<FinalResult> scores = list.stream()
                    .map(p -> finalResultByPlacement.get(p.getId()))
                    .filter(fr -> fr != null && fr.getPublishedAt() != null && fr.getFinalScore() != null)
                    .toList();
                Double avg = scores.isEmpty() ? null : round2(
                    scores.stream().mapToDouble(fr -> fr.getFinalScore().doubleValue()).average().orElse(0.0)
                );
                return CompanyStatItem.builder()
                    .companyName(entry.getKey())
                    .internCount(list.size())
                    .completedCount(completed)
                    .averageScore(avg)
                    .build();
            })
            .sorted(Comparator.comparingInt(CompanyStatItem::getInternCount).reversed()
                .thenComparing(CompanyStatItem::getCompanyName))
            .limit(8)
            .toList();
    }

    private List<LecturerLoadItem> buildLecturerWorkloads(
        UUID termId,
        UUID scopedDeptId,
        List<InternshipPlacement> livePlacements,
        Map<UUID, FinalResult> finalResultByPlacement
    ) {
        List<User> lecturers = (scopedDeptId != null
            ? userRepository.findByDepartmentIdAndRole(scopedDeptId, UserRole.LECTURER)
            : userRepository.findByRole(UserRole.LECTURER))
            .stream()
            .filter(u -> Boolean.TRUE.equals(u.getIsActive()))
            .toList();

        Map<UUID, Integer> quotaMap = quotaRepository.findByTermId(termId).stream()
            .collect(Collectors.toMap(
                q -> q.getLecturer().getId(),
                q -> q.getMaxStudents() != null ? q.getMaxStudents() : 15,
                Math::max
            ));

        Map<UUID, List<InternshipPlacement>> byLecturer = livePlacements.stream()
            .filter(p -> p.getLecturer() != null)
            .collect(Collectors.groupingBy(p -> p.getLecturer().getId()));

        return lecturers.stream()
            .map(lec -> {
                List<InternshipPlacement> assigned = byLecturer.getOrDefault(lec.getId(), List.of());
                int published = (int) assigned.stream()
                    .map(p -> finalResultByPlacement.get(p.getId()))
                    .filter(fr -> fr != null && fr.getPublishedAt() != null)
                    .count();
                return LecturerLoadItem.builder()
                    .lecturerName(lec.getFullName())
                    .lecturerEmail(lec.getEmail())
                    .assignedCount(assigned.size())
                    .maxQuota(quotaMap.getOrDefault(lec.getId(), 15))
                    .publishedCount(published)
                    .build();
            })
            .filter(item -> item.getAssignedCount() > 0 || scopedDeptId != null)
            .sorted(Comparator.comparingInt(LecturerLoadItem::getAssignedCount).reversed()
                .thenComparing(LecturerLoadItem::getLecturerName))
            .limit(12)
            .toList();
    }

    private String companyDisplayName(InternshipPlacement p) {
        if (p.getCompany() != null && p.getCompany().getCompanyName() != null) {
            return p.getCompany().getCompanyName();
        }
        if (p.getStudentFoundApplication() != null && p.getStudentFoundApplication().getHostName() != null) {
            return p.getStudentFoundApplication().getHostName();
        }
        return "Doanh nghiệp tự liên hệ";
    }

    private static double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }

    private static double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
