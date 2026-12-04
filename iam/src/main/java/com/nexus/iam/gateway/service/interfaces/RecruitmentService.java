package com.nexus.iam.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public interface RecruitmentService {
    ResponseEntity<?> createRecruitment(String recruitment, Long empId, String authToken);

    ResponseEntity<?> getAllRecruitments(
            Long orgId,
            Boolean isActive,
            Long empId,
            String hiringType,
            String hiringStatus,
            Integer pageNo,
            Integer pageOffset,
            String authToken);

    ResponseEntity<?> updateRecruitment(String recruitment, Long empId, String authToken);

    ResponseEntity<?> getRecruitment(Long id, String authToken);

    ResponseEntity<?> getClosedRecruitments(
            Long orgId, Integer pageNo, Integer pageOffset, String authToken);

    ResponseEntity<?> createApplicantWithDocuments(
            Long recruitmentId,
            String applicant,
            MultipartFile resume,
            MultipartFile coverLetter,
            String authToken);

    ResponseEntity<?> getAllApplicants(
            Long recruitmentId,
            String status,
            String name,
            Character gender,
            Integer minAge,
            Integer maxAge,
            LocalDate appliedFromDate,
            LocalDate appliedToDate,
            Integer yearsOfExperience,
            Integer pageNo,
            Integer pageSize,
            String authToken);

    ResponseEntity<?> getApplicantById(Long id, String authToken);

    ResponseEntity<?> getRecruitmentAnalytics(Long orgId, String authToken);

    ResponseEntity<?> addApplicantEducation(String education, Long applicantId, String authToken);

    ResponseEntity<?> addApplicantExperience(String experience, Long applicantId, String authToken);

    ResponseEntity<?> addApplicantSkill(String skill, Long applicantId, String authToken);

    ResponseEntity<?> updateApplicant(String payload, Long userId, String authToken);

    ResponseEntity<?> getOpeningsToday(
            Integer pageNo,
            Integer pageOffset,
            String status,
            String orgName,
            String location,
            String query,
            String authToken);

    ResponseEntity<?> getOpeningsBeforeToday(
            Integer pageNo,
            Integer pageOffset,
            String status,
            String orgName,
            String location,
            String query,
            String authToken);

    ResponseEntity<?> getPositionPieGraph(String authToken);

    ResponseEntity<?> getExperienceWiseOpenings(String authToken);

    ResponseEntity<?> getCompanyWiseOpeningCount(
            Integer pageNo, Integer pageOffset, String authToken);

    ResponseEntity<?> getRecruitmentApplicantView(Long id, String authToken);

    ResponseEntity<?> getRecruitmentFilters(String authToken);

    ResponseEntity<?> getRecruitmentByName(
            String name, Integer pageNo, Integer pageOffset, String authToken);

    ResponseEntity<?> addApplicantDocument(MultipartFile document, Long userId, String authToken);

    ResponseEntity<?> deleteApplicantDocument(Long userId, Long hrDocumentId, String authToken);

    ResponseEntity<?> applyApplicantRecruitment(String application, String authToken);

    ResponseEntity<?> hasApplicantApplied(Long recruitmentId, Long userId, String authToken);

    ResponseEntity<?> getApplicantApplications(
            Long userId, Integer pageNo, Integer pageOffset, String status, String authToken);

    ResponseEntity<?> getApplicantApplicationWithStatus(
            Long userId, Long recruitmentId, String authToken);

    // New dashboard endpoints
    ResponseEntity<?> getCompanyInsights(String authToken);

    ResponseEntity<?> getDashboardStats(String authToken);

    ResponseEntity<?> getApplicantByApplicantId(Long id, String authToken);

    ResponseEntity<?> getApplicantByRecruitmentMapping(
            Long applicantId, Long recruitmentId, String authToken);

    ResponseEntity<?> updateApplicantRecruitmentStatus(
            Long applicantId, Long recruitmentId, String request, String authToken);

    // Interview listing endpoints
    ResponseEntity<?> getAllScheduledInterviews(
            Long orgId,
            Integer pageNo,
            Integer pageOffset,
            String interviewType,
            String interviewMode,
            String startDate,
            String endDate,
            String authToken);

    ResponseEntity<?> getMyInterviews(
            Long orgId,
            String interviewerEmail,
            Integer pageNo,
            Integer pageOffset,
            String interviewType,
            String interviewMode,
            String startDate,
            String endDate,
            String authToken);

    // Bookmark endpoints
    ResponseEntity<?> bookmarkRecruitment(Long recruitmentId, Long userId, String authToken);

    ResponseEntity<?> unbookmarkRecruitment(Long recruitmentId, Long userId, String authToken);

    ResponseEntity<?> hasBookmarkedRecruitment(Long recruitmentId, Long userId, String authToken);

    ResponseEntity<?> getBookmarkedRecruitments(
            Long userId, Integer pageNo, Integer pageOffset, String authToken);

    ResponseEntity<?> getBookmarkCount(Long recruitmentId, String authToken);
}
