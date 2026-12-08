package com.employee.employee_managment.dto;

import java.math.BigDecimal;

public record SalarySummaryRow(
        Long employeeId,
        String employeeCode,
        String employeeName,
        String departmentName,
        String designation,
        BigDecimal basicSalary,
        BigDecimal allowances,
        BigDecimal bonuses,
        BigDecimal deductions,
        BigDecimal grossSalary,
        BigDecimal netSalary
) {
}
