package com.nexus.hr.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * A single monthly payout (payroll record) for an employee.
 * Exposes pay slip (salary slip) metadata so clients can download the pay slip PDF.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeePayoutDto {

    /** Payroll record id. */
    private Long payrollId;

    /** Employee (IAM user) id this payout belongs to. */
    private Long employeeId;

    /** Organization id. */
    private Long orgId;

    /** Payout period month name, e.g. JANUARY. */
    private String month;

    /** Payout period month number 1-12. */
    private Integer monthNumber;

    /** Payout period year. */
    private Integer year;

    private Double basePay;

    private Double hra;

    private Double totalBonuses;

    private Double totalDeductions;

    private Double pf;

    private Double others;

    private Double grossPay;

    /** Net amount paid out to the employee. */
    private Double netPay;

    /** PaymentStatus: PENDING, COMPLETED, FAILED, CANCELLED, NOT_PROCESSED. */
    private String paymentStatus;

    /** When payment was made (ISO-8601), null if not paid yet. */
    private String paidOn;

    /** Bank / payment provider reference id. */
    private String paymentReferenceId;

    /** Pay slip document (PDF stored in DMS). Null when no pay slip has been generated yet. */
    private HrDocumentDto salarySlip;

    /** Bonus line items. */
    private List<PayoutLineDto> bonuses;

    /** Deduction line items. */
    private List<PayoutLineDto> deductions;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PayoutLineDto {
        private String type;
        private Double amount;
        private String description;
    }
}
