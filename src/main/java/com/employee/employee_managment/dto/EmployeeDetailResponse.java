package com.employee.employee_managment.dto;

import com.employee.employee_managment.entity.EmploymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record EmployeeDetailResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String address,
        Long departmentId,
        String departmentName,
        String designation,
        LocalDate joiningDate,
        BigDecimal basicSalary,
        EmploymentStatus employmentStatus,
        LocalDateTime createdAt,
        List<AllowanceResponse> allowances,
        List<DeductionResponse> deductions,
        BigDecimal totalAllowances,
        BigDecimal totalBonuses,
        BigDecimal totalDeductions,
        long payrollCount,
        BigDecimal lastNetSalary
) {
}
