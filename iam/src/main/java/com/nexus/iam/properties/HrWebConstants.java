package com.nexus.iam.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class HrWebConstants {

    @Value("${hr.analytics.url}")
    private String hrAnalytics;

    @Value("${hr.analytics.employee.url}")
    private String hrAnalyticsEmployee;

    @Value("${hr.analytics.leaves.url}")
    private String hrAnalyticsLeaves;

    @Value("${hr.analytics.payroll.url}")
    private String hrAnalyticsPayroll;

    @Value("${hr.analytics.employee.avg-strength.url}")
    private String hrAnalyticsEmployeeAvgStrength;

    @Value("${hr.analytics.leave.type-distribution.url}")
    private String hrAnalyticsLeaveTypeDistribution;

    @Value("${hr.analytics.employee.check-in-check-out.url}")
    private String hrAnalyticsEmployeeCheckInCheckOut;

    @Value("${hr.analytics.employee.break-start-end.url}")
    private String hrAnalyticsEmployeeBreakStartEnd;

    @Value("${hr.analytics.payroll.yearly.url}")
    private String hrAnalyticsPayrollYearly;

    @Value("${hr.analytics.payroll.role-wise.url}")
    private String hrAnalyticsPayrollRoleWise;

    @Value("${hr.analytics.payroll.overtime-anomaly.url}")
    private String hrAnalyticsPayrollOvertimeAnomaly;

    @Value("${hr.analytics.leaves.department-wise.url}")
    private String hrAnalyticsLeavesDepartmentWise;

    @Value("${hr.analytics.leaves.role-wise.url}")
    private String hrAnalyticsLeavesRoleWise;

    @Value("${hr.analytics.employee.weekly-strength.url}")
    private String hrAnalyticsEmployeeWeeklyStrength;

    @Value("${hr.analytics.employee.weekly-working-hours.url}")
    private String hrAnalyticsEmployeeWeeklyWorkingHours;

    @Value("${hr.analytics.employee.weekly-check-in-check-out.url}")
    private String hrAnalyticsEmployeeWeeklyCheckInCheckOut;

    @Value("${hr.analytics.hero-analytics.url}")
    private String hrAnalyticsHeroAnalytics;

    @Value("${hr.employee.url}")
    private String hrEmployee;

    @Value("${hr.employee.paycheck.url}")
    private String hrEmployeePaycheck;

    @Value("${hr.employee.paycheck.trailing.url}")
    private String hrEmployeePaycheckTrailing;

    @Value("${hr.employee.init.url}")
    private String hrEmployeeInit;

    @Value("${hr.employee.details.url}")
    private String hrEmployeeDetails;

    @Value("${hr.employee.paycheck.add.url}")
    private String hrEmployeePaycheckAdd;

    @Value("${hr.employee.onNoticePeriod.url}")
    private String hrEmployeeOnNoticePeriod;

    @Value("${hr.employee.directory.url}")
    private String hrEmployeeDirectory;

    @Value("${hr.orgs.url}")
    private String hrOrgs;

    @Value("${hr.orgs.by-id.account-info.url}")
    private String hrOrgsByIdAccountInfo;

    @Value("${hr.orgs.by-id.addresses.url}")
    private String hrOrgsByIdAddresses;

    @Value("${hr.orgs.by-id.addresses.by-address-id.url}")
    private String hrOrgsByIdAddressesByAddressId;

    @Value("${hr.payroll.url}")
    private String hrPayroll;

    @Value("${hr.payroll.initiate.monthly.url}")
    private String hrPayrollInitiateMonthly;

    @Value("${hr.payroll.employee-payouts.employeeId.by-employee-id.url}")
    private String hrPayrollEmployeePayoutsEmployeeIdByEmployeeId;

    @Value("${hr.payroll.processed.url}")
    private String hrPayrollProcessed;

    @Value("${hr.payroll.graphs.url}")
    private String hrPayrollGraphs;

    @Value("${hr.payroll.insights.url}")
    private String hrPayrollInsights;

    @Value("${hr.applicants.url}")
    private String hrApplicants;

    @Value("${hr.recruitment.url}")
    private String hrRecruitment;

    @Value("${hr.applicants.trailing.url}")
    private String hrApplicantsTrailing;

    @Value("${hr.recruitment.trailing.url}")
    private String hrRecruitmentTrailing;

    @Value("${hr.recruitment.applicant.url}")
    private String hrRecruitmentApplicant;

    @Value("${hr.recruitment.bookmark.url}")
    private String hrRecruitmentBookmark;

    @Value("${hr.recruitment.interviews.url}")
    private String hrRecruitmentInterviews;

    @Value("${hr.recruitment.by-id.url}")
    private String hrRecruitmentById;

    @Value("${hr.recruitment.closed.url}")
    private String hrRecruitmentClosed;

    @Value("${hr.applicants.userId.by-id.url}")
    private String hrApplicantsUserIdById;

    @Value("${hr.recruitment.analytics.url}")
    private String hrRecruitmentAnalytics;

    @Value("${hr.applicants.education.url}")
    private String hrApplicantsEducation;

    @Value("${hr.applicants.experience.url}")
    private String hrApplicantsExperience;

    @Value("${hr.applicants.skill.url}")
    private String hrApplicantsSkill;

    @Value("${hr.recruitment.openings-today.url}")
    private String hrRecruitmentOpeningsToday;

    @Value("${hr.recruitment.openings-before-today.url}")
    private String hrRecruitmentOpeningsBeforeToday;

    @Value("${hr.recruitment.position-pie-graph.url}")
    private String hrRecruitmentPositionPieGraph;

    @Value("${hr.recruitment.openings-experience-wise.url}")
    private String hrRecruitmentOpeningsExperienceWise;

    @Value("${hr.recruitment.company-wise-opening-count.url}")
    private String hrRecruitmentCompanyWiseOpeningCount;

    @Value("${hr.recruitment.applicant-view.by-id.url}")
    private String hrRecruitmentApplicantViewById;

    @Value("${hr.recruitment.filter.url}")
    private String hrRecruitmentFilter;

    @Value("${hr.recruitment.name.url}")
    private String hrRecruitmentName;

    @Value("${hr.applicants.document.url}")
    private String hrApplicantsDocument;

    @Value("${hr.recruitment.applicant.apply.url}")
    private String hrRecruitmentApplicantApply;

    @Value("${hr.recruitment.has-applied.url}")
    private String hrRecruitmentHasApplied;

    @Value("${hr.recruitment.applicant.applications.url}")
    private String hrRecruitmentApplicantApplications;

    @Value("${hr.recruitment.applicant.application.with-status.url}")
    private String hrRecruitmentApplicantApplicationWithStatus;

    @Value("${hr.recruitment.company-insights.url}")
    private String hrRecruitmentCompanyInsights;

    @Value("${hr.recruitment.dashboard-stats.url}")
    private String hrRecruitmentDashboardStats;

    @Value("${hr.applicants.by-id.url}")
    private String hrApplicantsById;

    @Value("${hr.recruitment.applicant.recruitment-mapping.url}")
    private String hrRecruitmentApplicantRecruitmentMapping;

    @Value("${hr.recruitment.applicant.recruitment-mapping.status.url}")
    private String hrRecruitmentApplicantRecruitmentMappingStatus;

    @Value("${hr.recruitment.interviews.scheduled.url}")
    private String hrRecruitmentInterviewsScheduled;

    @Value("${hr.recruitment.interviews.my-interviews.url}")
    private String hrRecruitmentInterviewsMyInterviews;

    @Value("${hr.recruitment.bookmark.status.url}")
    private String hrRecruitmentBookmarkStatus;

    @Value("${hr.recruitment.bookmarks.url}")
    private String hrRecruitmentBookmarks;

    @Value("${hr.recruitment.bookmark.count.url}")
    private String hrRecruitmentBookmarkCount;

    @Value("${hr.applicants.without-documents.url}")
    private String hrApplicantsWithoutDocuments;

    @Value("${hr.requests.url}")
    private String hrRequests;

    @Value("${hr.requests.trailing.url}")
    private String hrRequestsTrailing;

    @Value("${hr.requests.all.url}")
    private String hrRequestsAll;

    @Value("${hr.requests.action.url}")
    private String hrRequestsAction;

    @Value("${hr.requests.closed.url}")
    private String hrRequestsClosed;

    @Value("${hr.requests.insights.url}")
    private String hrRequestsInsights;

    @Value("${hr.requests.today.url}")
    private String hrRequestsToday;

    @Value("${hr.time-management.url}")
    private String hrTimeManagement;

    @Value("${hr.time-management.attendance.url}")
    private String hrTimeManagementAttendance;

    @Value("${hr.time-management.toggle-attendance.emp-id.url}")
    private String hrTimeManagementToggleAttendanceEmpId;

    @Value("${hr.time-management.get-this-month-attendance.url}")
    private String hrTimeManagementGetThisMonthAttendance;

    @Value("${hr.time-management.attendance.quick-update.url}")
    private String hrTimeManagementAttendanceQuickUpdate;
}
