package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.RecruitmentService;
import com.nexus.iam.properties.HrWebConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RecruitmentServiceImpl implements RecruitmentService {

    private final WebConstants webConstants;
    private final HrWebConstants hr;
    private final RestService restService;
    private final CommonUtils commonUtils;

    @Override
    public ResponseEntity<?> createRecruitment(String recruitment, Long empId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentTrailing())
                        .queryParam("empId", empId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(
                        builder.toUriString(), recruitment, headers, HttpMethod.POST, empId);
        return response;
    }

    @Override
    public ResponseEntity<?> getAllRecruitments(
            Long orgId,
            Boolean isActive,
            Long empId,
            String hiringType,
            String hiringStatus,
            Integer pageNo,
            Integer pageOffset,
            String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentTrailing())
                        .queryParam("orgId", orgId)
                        .queryParam("isActive", isActive)
                        .queryParam("empId", empId)
                        .queryParam("hiringType", hiringType)
                        .queryParam("hiringStatus", hiringStatus)
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<?> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, empId);
        return response;
    }

    @Override
    public ResponseEntity<?> updateRecruitment(String recruitment, Long empId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentTrailing())
                        .queryParam("empId", empId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<?> response =
                restService.iamRestCall(builder.toUriString(), recruitment, headers, HttpMethod.PUT, empId);
        return response;
    }

    @Override
    public ResponseEntity<?> getRecruitment(Long id, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(CommonUtils.buildUrl(hr.getHrRecruitmentById(), id));
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getClosedRecruitments(
            Long orgId, Integer pageNo, Integer pageOffset, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentClosed())
                        .queryParam("orgId", orgId)
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> createApplicantWithDocuments(
            Long recruitmentId,
            String applicant,
            MultipartFile resume,
            MultipartFile coverLetter,
            String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsTrailing())
                        .queryParam("recruitmentId", recruitmentId);
        Map<String, String> headers = multipartHeaders(authToken);
        Map<String, Object> payload = new ConcurrentHashMap<>();
        payload.put("applicant", applicant);
        payload.put("resume", resume);
        payload.put("coverLetter", coverLetter);
        payload.put("recruitmentId", recruitmentId);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), payload, headers, HttpMethod.POST, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getAllApplicants(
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
            String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsTrailing())
                        .queryParam("recruitmentId", recruitmentId)
                        .queryParam("status", status)
                        .queryParam("name", name)
                        .queryParam("gender", gender)
                        .queryParam("minAge", minAge)
                        .queryParam("maxAge", maxAge)
                        .queryParam("appliedFromDate", appliedFromDate)
                        .queryParam("appliedToDate", appliedToDate)
                        .queryParam("yearsOfExperience", yearsOfExperience)
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageSize", pageSize);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getApplicantById(Long id, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                        CommonUtils.buildUrl(hr.getHrApplicantsUserIdById(), id));
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getRecruitmentAnalytics(Long orgId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentAnalytics())
                        .queryParam("orgId", orgId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> addApplicantEducation(
            String education, Long applicantId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsEducation())
                        .queryParam("userId", applicantId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), education, headers, HttpMethod.POST, null);
        return response;
    }

    @Override
    public ResponseEntity<?> addApplicantExperience(
            String experience, Long applicantId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsExperience())
                        .queryParam("userId", applicantId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), experience, headers, HttpMethod.POST, null);
        return response;
    }

    @Override
    public ResponseEntity<?> addApplicantSkill(String skill, Long applicantId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsSkill())
                        .queryParam("userId", applicantId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), skill, headers, HttpMethod.POST, null);
        return response;
    }

    @Override
    public ResponseEntity<?> updateApplicant(String payload, Long userId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsTrailing())
                        .queryParam("userId", userId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), payload, headers, HttpMethod.PUT, userId);
        return response;
    }

    @Override
    public ResponseEntity<?> getOpeningsToday(
            Integer pageNo,
            Integer pageOffset,
            String status,
            String orgName,
            String location,
            String query,
            String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentOpeningsToday())
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset)
                        .queryParam("status", status)
                        .queryParam("orgName", orgName)
                        .queryParam("location", location)
                        .queryParam("query", query);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getOpeningsBeforeToday(
            Integer pageNo,
            Integer pageOffset,
            String status,
            String orgName,
            String location,
            String query,
            String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentOpeningsBeforeToday())
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset)
                        .queryParam("status", status)
                        .queryParam("orgName", orgName)
                        .queryParam("location", location)
                        .queryParam("query", query);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getPositionPieGraph(String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentPositionPieGraph());
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getExperienceWiseOpenings(String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentOpeningsExperienceWise());
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getCompanyWiseOpeningCount(
            Integer pageNo, Integer pageOffset, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentCompanyWiseOpeningCount())
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getRecruitmentApplicantView(Long id, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                        CommonUtils.buildUrl(hr.getHrRecruitmentApplicantViewById(), id));
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getRecruitmentFilters(String authToken) {

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(hr.getHrRecruitmentFilter());
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getRecruitmentByName(
            String name, Integer pageNo, Integer pageOffset, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentName())
                        .queryParam("name", name)
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> addApplicantDocument(
            MultipartFile document, Long userId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsDocument())
                        .queryParam("userId", userId);
        Map<String, String> headers = multipartHeaders(authToken);
        Map<String, Object> payload = new ConcurrentHashMap<>();
        payload.put("document", document);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), payload, headers, HttpMethod.POST, userId);
        return response;
    }

    @Override
    public ResponseEntity<?> deleteApplicantDocument(
            Long userId, Long hrDocumentId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrApplicantsDocument())
                        .queryParam("userId", userId)
                        .queryParam("hrDocumentId", hrDocumentId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.DELETE, userId);
        return response;
    }

    @Override
    public ResponseEntity<?> applyApplicantRecruitment(String application, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentApplicantApply());
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), application, headers, HttpMethod.POST, null);
        return response;
    }

    @Override
    public ResponseEntity<?> hasApplicantApplied(Long recruitmentId, Long userId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentHasApplied())
                        .queryParam("recruitmentId", recruitmentId)
                        .queryParam("userId", userId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getApplicantApplications(
            Long userId, Integer pageNo, Integer pageOffset, String status, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentApplicantApplications())
                        .queryParam("userId", userId)
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset)
                        .queryParam("status", status);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getApplicantApplicationWithStatus(
            Long userId, Long recruitmentId, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentApplicantApplicationWithStatus())
                        .queryParam("userId", userId)
                        .queryParam("recruitmentId", recruitmentId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getCompanyInsights(String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentCompanyInsights());
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getDashboardStats(String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentDashboardStats());
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getApplicantByApplicantId(Long id, String authToken) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(CommonUtils.buildUrl(hr.getHrApplicantsById(), id));
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getApplicantByRecruitmentMapping(
            Long applicantId, Long recruitmentId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentApplicantRecruitmentMapping())
                        .queryParam("applicantId", applicantId)
                        .queryParam("recruitmentId", recruitmentId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> updateApplicantRecruitmentStatus(
            Long applicantId, Long recruitmentId, String request, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentApplicantRecruitmentMappingStatus())
                        .queryParam("applicantId", applicantId)
                        .queryParam("recruitmentId", recruitmentId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), request, headers, HttpMethod.PUT, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getAllScheduledInterviews(
            Long orgId,
            Integer pageNo,
            Integer pageOffset,
            String interviewType,
            String interviewMode,
            String startDate,
            String endDate,
            String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentInterviewsScheduled())
                        .queryParam("orgId", orgId)
                        .queryParam("pageNo", pageNo != null ? pageNo : 0)
                        .queryParam("pageOffset", pageOffset != null ? pageOffset : 10);
        if (interviewType != null) builder.queryParam("interviewType", interviewType);
        if (interviewMode != null) builder.queryParam("interviewMode", interviewMode);
        if (startDate != null) builder.queryParam("startDate", startDate);
        if (endDate != null) builder.queryParam("endDate", endDate);

        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getMyInterviews(
            Long orgId,
            String interviewerEmail,
            Integer pageNo,
            Integer pageOffset,
            String interviewType,
            String interviewMode,
            String startDate,
            String endDate,
            String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentInterviewsMyInterviews())
                        .queryParam("orgId", orgId)
                        .queryParam("interviewerEmail", interviewerEmail)
                        .queryParam("pageNo", pageNo != null ? pageNo : 0)
                        .queryParam("pageOffset", pageOffset != null ? pageOffset : 10);
        if (interviewType != null) builder.queryParam("interviewType", interviewType);
        if (interviewMode != null) builder.queryParam("interviewMode", interviewMode);
        if (startDate != null) builder.queryParam("startDate", startDate);
        if (endDate != null) builder.queryParam("endDate", endDate);

        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> bookmarkRecruitment(Long recruitmentId, Long userId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentBookmark())
                        .queryParam("recruitmentId", recruitmentId)
                        .queryParam("userId", userId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.POST, null);
        return response;
    }

    @Override
    public ResponseEntity<?> unbookmarkRecruitment(
            Long recruitmentId, Long userId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentBookmark())
                        .queryParam("recruitmentId", recruitmentId)
                        .queryParam("userId", userId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.DELETE, null);
        return response;
    }

    @Override
    public ResponseEntity<?> hasBookmarkedRecruitment(
            Long recruitmentId, Long userId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentBookmarkStatus())
                        .queryParam("recruitmentId", recruitmentId)
                        .queryParam("userId", userId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getBookmarkedRecruitments(
            Long userId, Integer pageNo, Integer pageOffset, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentBookmarks())
                        .queryParam("userId", userId)
                        .queryParam("pageNo", pageNo != null ? pageNo : 0)
                        .queryParam("pageOffset", pageOffset != null ? pageOffset : 10);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    @Override
    public ResponseEntity<?> getBookmarkCount(Long recruitmentId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(hr.getHrRecruitmentBookmarkCount())
                        .queryParam("recruitmentId", recruitmentId);
        Map<String, String> headers = headers(authToken);
        ResponseEntity<String> response =
                restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
        return response;
    }

    private Map<String, String> headers(String authToken) {
        return org.springframework.util.ObjectUtils.isEmpty(authToken)
                ? null
                : commonUtils.buildJsonHeaders(authToken);
    }

    private Map<String, String> multipartHeaders(String authToken) {
        return org.springframework.util.ObjectUtils.isEmpty(authToken)
                ? null
                : commonUtils.buildMultipartHeaders(authToken);
    }
}
