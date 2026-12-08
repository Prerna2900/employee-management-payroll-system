package com.employee.employee_managment.dto;

import com.employee.employee_managment.entity.AllowanceType;

import java.math.BigDecimal;

public record AllowanceResponse(
        Long id,
        Long employeeId,
        String name,
        BigDecimal amount,
        AllowanceType type
) {
}
