package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/iam/recruitment")
public class RecruitmentController {
    private final RecruitmentService recruitmentService;

    @PostMapping("/")
    public ResponseEntity<?> createRecruitment(
            @RequestParam Long empId,
            @RequestBody String recruitment,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.createRecruitment(recruitment, empId, authToken);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRecruitmentById(
            @PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getRecruitment(id, authToken);
    }

    @GetMapping("/")
    public ResponseEntity<?> getAllRecruitments(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam Long orgId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Long empId,
            @RequestParam(required = false) String hiringType,
            @RequestParam(required = false) String hiringStatus,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getAllRecruitments(
                orgId, isActive, empId, hiringType, hiringStatus, pageNo, pageOffset, authToken);
    }

    @PutMapping("/")
    public ResponseEntity<?> updateRecruitment(
            @RequestParam Long empId,
            @RequestBody String recruitment,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.updateRecruitment(recruitment, empId, authToken);
    }

    @GetMapping("/closed")
    public ResponseEntity<?> closeRecruitment(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam Long orgId,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getClosedRecruitments(orgId, pageNo, pageOffset, authToken);
    }

    @PostMapping(
            value = "/applicant",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createApplicantWithDocuments(
            @RequestPart(value = "coverLetter", required = false) MultipartFile coverLetter,
            @RequestPart("recruitmentId") Long recruitmentId,
            @RequestPart("applicant") String applicant,
            @RequestPart(value = "resume", required = false) MultipartFile resume,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.createApplicantWithDocuments(
                recruitmentId, applicant, resume, coverLetter, authToken);
    }

    @GetMapping("/applicant")
    public ResponseEntity<?> getAllApplicants(
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam Long recruitmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Character gender,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate appliedFromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate appliedToDate,
            @RequestParam(required = false) Integer yearsOfExperience,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getAllApplicants(
                recruitmentId,
                status,
                name,
                gender,
                minAge,
                maxAge,
                appliedFromDate,
                appliedToDate,
                yearsOfExperience,
                pageNo,
                pageSize,
                authToken);
    }

    @GetMapping("/applicant/applicantId/{id}")
    public ResponseEntity<?> getApplicantByApplicantId(
            @PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getApplicantByApplicantId(id, authToken);
    }

    /**
     * Get applicant by recruitment mapping using applicant ID and recruitment ID Returns applicant
     * with active collections and only the application documents associated with the specific
     * recruitment mapping
     *
     * @param applicantId   Applicant ID
     * @param recruitmentId Recruitment ID
     * @return Applicant details with recruitment-scoped documents
     */
    @GetMapping("/applicant/recruitment-mapping")
    public ResponseEntity<?> getApplicantByRecruitmentMapping(
            @RequestParam Long recruitmentId,
            @RequestParam Long applicantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getApplicantByRecruitmentMapping(
                applicantId, recruitmentId, authToken);
    }

    /**
     * Update applicant recruitment status (Schedule interview, accept, reject, etc.)
     *
     * @param applicantId   Applicant ID
     * @param recruitmentId Recruitment ID
     * @param request       Status update request containing status and optional interview details
     * @return Success message
     */
    @PutMapping("/applicant/recruitment-mapping/status")
    public ResponseEntity<?> updateApplicantRecruitmentStatus(
            @RequestBody String request,
            @RequestParam Long applicantId,
            @RequestParam Long recruitmentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.updateApplicantRecruitmentStatus(
                applicantId, recruitmentId, request, authToken);
    }

    /**
     * Get applicant by ID
     *
     * @param id Applicant ID
     * @return Applicant details
     */
    @GetMapping("/applicant/{id}")
    public ResponseEntity<?> getApplicantById(
            @PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getApplicantById(id, authToken);
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getRecruitmentAnalytics(
            @RequestParam Long orgId, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getRecruitmentAnalytics(orgId, authToken);
    }

    @PostMapping("/applicant/education")
    public ResponseEntity<?> addApplicantEducation(
            @RequestParam Long userId,
            @RequestBody String education,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.addApplicantEducation(education, userId, authToken);
    }

    @PostMapping("/applicant/experience")
    public ResponseEntity<?> addApplicantExperience(
            @RequestParam Long userId,
            @RequestBody String experience,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.addApplicantExperience(experience, userId, authToken);
    }

    @PostMapping("/applicant/skill")
    public ResponseEntity<?> addApplicantSkill(
            @RequestParam Long userId,
            @RequestBody String skill,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.addApplicantSkill(skill, userId, authToken);
    }

    @PutMapping("/applicant")
    public ResponseEntity<?> updateApplicant(
            @RequestParam Long userId,
            @RequestBody String payload,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.updateApplicant(payload, userId, authToken);
    }

    @GetMapping("/openings-today")
    public ResponseEntity<?> getOpeningsToday(
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orgName,
            @RequestParam(required = false) String location,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getOpeningsToday(
                pageNo, pageOffset, status, orgName, location, query, authToken);
    }

    @GetMapping("/openings-before-today")
    public ResponseEntity<?> getOpeningsBeforeToday(
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orgName,
            @RequestParam(required = false) String location,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getOpeningsBeforeToday(
                pageNo, pageOffset, status, orgName, location, query, authToken);
    }

    @GetMapping("/position-pie-graph")
    public ResponseEntity<?> getPositionPieGraph(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getPositionPieGraph(authToken);
    }

    @GetMapping("/openings-experience-wise")
    public ResponseEntity<?> getExperienceWiseOpenings(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getExperienceWiseOpenings(authToken);
    }

    @GetMapping("/company-wise-opening-count")
    public ResponseEntity<?> getCompanyWiseOpeningCount(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getCompanyWiseOpeningCount(pageNo, pageOffset, authToken);
    }

    @GetMapping("/applicant-view/{id}")
    public ResponseEntity<?> getRecruitmentApplicantView(
            @PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getRecruitmentApplicantView(id, authToken);
    }

    @GetMapping("/filter")
    public ResponseEntity<?> getRecruitmentFilters(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getRecruitmentFilters(authToken);
    }

    @GetMapping("/name")
    public ResponseEntity<?> getRecruitmentByName(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getRecruitmentByName(name, pageNo, pageOffset, authToken);
    }

    @PostMapping(value = "/applicant/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addApplicantDocument(
            @RequestParam Long userId,
            @RequestParam("document") MultipartFile document,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.addApplicantDocument(document, userId, authToken);
    }

    @DeleteMapping("/applicant/document")
    public ResponseEntity<?> deleteApplicantDocument(
            @RequestParam Long hrDocumentId,
            @RequestParam Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.deleteApplicantDocument(userId, hrDocumentId, authToken);
    }

    @PostMapping("/applicant/apply")
    public ResponseEntity<?> applyApplicantRecruitment(
            @RequestBody String application, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.applyApplicantRecruitment(application, authToken);
    }

    @GetMapping("/has-applied")
    public ResponseEntity<?> hasApplicantApplied(
            @RequestParam Long userId,
            @RequestParam Long recruitmentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.hasApplicantApplied(recruitmentId, userId, authToken);
    }

    @GetMapping("/applicant/applications")
    public ResponseEntity<?> getApplicantApplications(
            @RequestParam(required = false) String status,
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getApplicantApplications(
                userId, pageNo, pageOffset, status, authToken);
    }

    @GetMapping("/applicant/application/with-status")
    public ResponseEntity<?> getApplicantApplicationWithStatus(
            @RequestParam Long recruitmentId,
            @RequestParam Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getApplicantApplicationWithStatus(userId, recruitmentId, authToken);
    }

    // New dashboard endpoints
    @GetMapping("/company-insights")
    public ResponseEntity<?> getCompanyInsights(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getCompanyInsights(authToken);
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<?> getDashboardStats(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getDashboardStats(authToken);
    }

    // Interview listing endpoints

    /**
     * Get all scheduled interviews for an organization
     *
     * @param orgId         Organization ID
     * @param pageNo        Page number (default 0)
     * @param pageOffset    Page size (default 10)
     * @param interviewType Filter by interview type
     * @param interviewMode Filter by interview mode
     * @param startDate     Filter by start date (yyyy-MM-dd)
     * @param endDate       Filter by end date (yyyy-MM-dd)
     * @return Paginated list of scheduled interviews
     */
    @GetMapping("/interviews/scheduled")
    public ResponseEntity<?> getAllScheduledInterviews(
            @RequestParam(required = false) String endDate,
            @RequestParam Long orgId,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false) String interviewType,
            @RequestParam(required = false) String interviewMode,
            @RequestParam(required = false) String startDate,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getAllScheduledInterviews(
                orgId, pageNo, pageOffset, interviewType, interviewMode, startDate, endDate, authToken);
    }

    /**
     * Get interviews where the current user is the interviewer
     *
     * @param orgId            Organization ID
     * @param interviewerEmail Interviewer email
     * @param pageNo           Page number (default 0)
     * @param pageOffset       Page size (default 10)
     * @param interviewType    Filter by interview type
     * @param interviewMode    Filter by interview mode
     * @param startDate        Filter by start date (yyyy-MM-dd)
     * @param endDate          Filter by end date (yyyy-MM-dd)
     * @return Paginated list of interviews for the interviewer
     */
    @GetMapping("/interviews/my-interviews")
    public ResponseEntity<?> getMyInterviews(
            @RequestParam(required = false) String endDate,
            @RequestParam Long orgId,
            @RequestParam String interviewerEmail,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false) String interviewType,
            @RequestParam(required = false) String interviewMode,
            @RequestParam(required = false) String startDate,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getMyInterviews(
                orgId,
                interviewerEmail,
                pageNo,
                pageOffset,
                interviewType,
                interviewMode,
                startDate,
                endDate,
                authToken);
    }

    // Public read-only bookmark count
    @GetMapping("/bookmark/count")
    public ResponseEntity<?> getBookmarkCount(
            @RequestParam Long recruitmentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getBookmarkCount(recruitmentId, authToken);
    }

    @PostMapping("/bookmark")
    public ResponseEntity<?> bookmarkRecruitment(
            @RequestParam Long userId,
            @RequestParam Long recruitmentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.bookmarkRecruitment(recruitmentId, userId, authToken);
    }

    @DeleteMapping("/bookmark")
    public ResponseEntity<?> unbookmarkRecruitment(
            @RequestParam Long userId,
            @RequestParam Long recruitmentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.unbookmarkRecruitment(recruitmentId, userId, authToken);
    }

    @GetMapping("/bookmark/status")
    public ResponseEntity<?> hasBookmarkedRecruitment(
            @RequestParam Long userId,
            @RequestParam Long recruitmentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.hasBookmarkedRecruitment(recruitmentId, userId, authToken);
    }

    @GetMapping("/bookmarks")
    public ResponseEntity<?> getBookmarkedRecruitments(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return recruitmentService.getBookmarkedRecruitments(userId, pageNo, pageOffset, authToken);
    }
}
