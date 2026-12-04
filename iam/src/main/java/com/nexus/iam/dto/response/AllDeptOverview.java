package com.nexus.iam.dto.response;

public record AllDeptOverview(Integer totalDepartments, Integer totalEmployees, Integer totalRoles,
                              Integer totalPermissions) {
}
