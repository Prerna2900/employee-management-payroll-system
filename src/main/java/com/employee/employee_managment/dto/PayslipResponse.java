package com.employee.employee_managment.dto;

import com.employee.employee_managment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PayslipResponse(
        String companyName,
        String companyEmail,
        String companyPhone,
        String companyAddress,
        String currencyCode,
        String currencySymbol,
        Long payrollId,
        String employeeCode,
        String employeeName,
        String designation,
        String departmentName,
        LocalDate joiningDate,
        int payMonth,
        int payYear,
        String monthLabel,
        BigDecimal basicSalary,
        List<AllowanceResponse> allowances,
        List<DeductionResponse> deductions,
        BigDecimal totalAllowances,
        BigDecimal totalBonuses,
        BigDecimal taxAmount,
        BigDecimal totalDeductions,
        BigDecimal grossSalary,
        BigDecimal netSalary,
        PaymentStatus paymentStatus,
        LocalDate paymentDate,
        LocalDateTime generatedAt
) {
}
