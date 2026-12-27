package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/iam/public/recruitment")
public class PublicRecruitmentController {

    private final RecruitmentService recruitmentService;

    @GetMapping("/applicant-view/{id}")
    public ResponseEntity<?> getPublicRecruitmentApplicantView(
            @PathVariable Long id,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getRecruitmentApplicantView(id, authToken);
    }

    @GetMapping("/filter")
    public ResponseEntity<?> getPublicRecruitmentFilters(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getRecruitmentFilters(authToken);
    }

    @GetMapping("/openings-today")
    public ResponseEntity<?> getPublicOpeningsToday(
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orgName,
            @RequestParam(required = false) String location,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getOpeningsToday(
                pageNo, pageOffset, status, orgName, location, query, authToken);
    }

    @GetMapping("/openings-before-today")
    public ResponseEntity<?> getPublicOpeningsBeforeToday(
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orgName,
            @RequestParam(required = false) String location,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getOpeningsBeforeToday(
                pageNo, pageOffset, status, orgName, location, query, authToken);
    }

    @GetMapping("/position-pie-graph")
    public ResponseEntity<?> getPublicPositionPieGraph(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getPositionPieGraph(authToken);
    }

    @GetMapping("/openings-experience-wise")
    public ResponseEntity<?> getPublicOpeningsExperienceWise(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getExperienceWiseOpenings(authToken);
    }

    @GetMapping("/company-wise-opening-count")
    public ResponseEntity<?> getPublicCompanyWiseOpeningCount(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getCompanyWiseOpeningCount(pageNo, pageOffset, authToken);
    }

    @GetMapping("/search")
    public ResponseEntity<?> getPublicRecruitmentSearch(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getRecruitmentByName(name, pageNo, pageOffset, authToken);
    }

    @GetMapping("/name")
    public ResponseEntity<?> getPublicRecruitmentByName(
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authToken) {
        return recruitmentService.getRecruitmentByName(name, pageNo, pageOffset, authToken);
    }
}
