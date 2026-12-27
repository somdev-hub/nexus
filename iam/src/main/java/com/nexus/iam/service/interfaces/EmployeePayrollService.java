package com.nexus.iam.service.interfaces;

import com.nexus.iam.dto.InitiateEmployeePayrollDto;
import org.springframework.http.ResponseEntity;

public interface EmployeePayrollService {
    ResponseEntity<?> initiatePayroll(
            InitiateEmployeePayrollDto initiateEmployeePayrollDto, String auth);

    /**
     * All monthly payouts for an employee (pay slip metadata included), latest first.
     *
     * @param employeeId employee (IAM user) id
     * @param auth       authorization header to forward to HR
     */
    ResponseEntity<?> getEmployeePayouts(Long employeeId, String auth);
}
