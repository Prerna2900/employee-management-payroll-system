package com.employee.employee_managment.dto;

import com.employee.employee_managment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PayrollResponse(
        Long id,
        Long employeeId,
        String employeeCode,
        String employeeName,
        String departmentName,
        String designation,
        int payMonth,
        int payYear,
        String monthLabel,
        BigDecimal basicSalary,
        BigDecimal totalAllowances,
        BigDecimal totalBonuses,
        BigDecimal taxAmount,
        BigDecimal totalDeductions,
        BigDecimal grossSalary,
        BigDecimal netSalary,
        PaymentStatus paymentStatus,
        LocalDate paymentDate,
        LocalDateTime generatedAt,
        String notes
) {
}
