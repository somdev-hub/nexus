package com.nexus.iam.dto.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeesAttendanceDto {
    private LocalDate date;
    private Long employeeId;
    private String employeeName;
    private String checkInTime;
    private String checkOutTime;
    private Double totalHoursWorked;
    private String status;
}
