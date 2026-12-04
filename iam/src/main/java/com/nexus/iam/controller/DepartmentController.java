package com.nexus.iam.controller;

import com.nexus.iam.annotation.LogActivity;
import com.nexus.iam.dto.EmployeePaycheckDto;
import com.nexus.iam.security.AuthenticationUtil;
import com.nexus.iam.service.interfaces.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iam/department")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;
    private final AuthenticationUtil keycloakTokenUtil;

    @LogActivity("Add Department")
    @PostMapping("/add")
    public ResponseEntity<?> addDepartment(
            @RequestParam("orgId") Long orgId,
            @RequestParam("deptName") String deptName,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (ObjectUtils.isEmpty(authHeader) || !keycloakTokenUtil.validateToken(authHeader)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.createDepartment(deptName, orgId, authHeader);
    }

    @LogActivity("Get Department Overview")
    @GetMapping("/overview")
    public ResponseEntity<?> getOverview(
            @RequestParam("orgId") Long orgId, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.getDepartmentOverview(orgId, token);
    }

    @LogActivity("Get All Departments Overview")
    @GetMapping("/allDept/overview")
    public ResponseEntity<?> getAllDeptOverview(
            @RequestParam("orgId") Long orgId, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.getAllDeptOverview(orgId, token);
    }

    @LogActivity("Fetch Department Roles")
    @GetMapping("/fetch/roles")
    public ResponseEntity<?> fetchDepartmentRoles(
            @RequestParam Long deptId, @RequestHeader("Authorization") String auth) {
        if (ObjectUtils.isEmpty(auth) || !keycloakTokenUtil.validateToken(auth)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.fetchDeparmentRoles(deptId);
    }

    @LogActivity("Fetch Department Roles Table")
    @GetMapping("/dept/roles/table")
    public ResponseEntity<?> fetchDepartmentRolesTable(
            @RequestParam Long orgId,
            @RequestParam(value = "pageNo", required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(value = "pageOffset", required = false, defaultValue = "10") Integer pageOffset,
            @RequestHeader("Authorization") String auth) {
        if (ObjectUtils.isEmpty(auth) || !keycloakTokenUtil.validateToken(auth)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.fetchDepartmentRolesTable(orgId, pageNo, pageOffset);
    }

    @LogActivity("Add Employee Paycheck")
    @PostMapping("/add/employee/paycheck")
    public ResponseEntity<?> addEmployeePaycheck(
            @RequestBody EmployeePaycheckDto employeePaycheckDto,
            @RequestHeader("Authorization") String auth) {
        if (ObjectUtils.isEmpty(auth) || !keycloakTokenUtil.validateToken(auth)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.addEmployeePaycheck(employeePaycheckDto, auth);
    }

    @LogActivity("Get Employee Paychecks")
    @GetMapping("/employee/paycheck")
    public ResponseEntity<?> getEmployeePaychecks(
            @RequestParam Long orgId,
            @RequestParam(value = "pageNo", required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(value = "pageOffset", required = false, defaultValue = "10") Integer pageOffset,
            @RequestHeader("Authorization") String authHeader) {

        if (ObjectUtils.isEmpty(authHeader) || !keycloakTokenUtil.validateToken(authHeader)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.getEmployeePaychecks(orgId, pageNo, pageOffset, authHeader);
    }

    @LogActivity("Get All Departments")
    @GetMapping("/allDepts")
    public ResponseEntity<?> getAllDepartments(
            @RequestParam Long orgId, @RequestHeader("Authorization") String authHeader) {
        if (ObjectUtils.isEmpty(authHeader) || !keycloakTokenUtil.validateToken(authHeader)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return departmentService.getAllDepts(orgId);
    }
}
