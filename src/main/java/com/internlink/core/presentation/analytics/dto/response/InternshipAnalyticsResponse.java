package com.internlink.core.presentation.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternshipAnalyticsResponse {

    private UUID termId;
    private String termName;
    private String scopeLabel;
    private boolean schoolWide;

    private int totalStudents;
    private int placedStudents;
    private double placementRate;
    private double averageTimeToOfferDays;
    private double satisfactionRating;

    private int letterReceivedCount;
    private int acceptanceFormsTotal;
    private int acceptanceFormsApproved;
    private int activeCompaniesCount;
    private int approvedJobsCount;
    private int totalVacancies;
    private int finalizedResultsCount;
    private int publishedResultsCount;
    private int passedCount;
    private int failedCount;
    private Double averageFinalScore;

    private ApplicationFunnel funnel;
    private List<SkillDemandItem> topDemandedSkills;
    private List<StatusCountItem> placementSources;
    private List<StatusCountItem> placementStatuses;
    private List<StatusCountItem> gradeDistribution;
    private List<DepartmentStatItem> departmentBreakdown;
    private List<CompanyStatItem> topCompanies;
    private List<LecturerLoadItem> lecturerWorkloads;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplicationFunnel {
        private long applied;
        private long interviewing;
        private long offered;
        private long placed;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillDemandItem {
        private String skillName;
        private long jobCount;
        private double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusCountItem {
        private String code;
        private String label;
        private long count;
        private double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentStatItem {
        private String code;
        private String name;
        private int totalStudents;
        private int placedStudents;
        private double placementRate;
        private int publishedResults;
        private Double averageScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyStatItem {
        private String companyName;
        private int internCount;
        private int completedCount;
        private Double averageScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LecturerLoadItem {
        private String lecturerName;
        private String lecturerEmail;
        private int assignedCount;
        private int maxQuota;
        private int publishedCount;
    }
}
