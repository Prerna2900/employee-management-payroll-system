package com.employee.employee_managment.dto;

import java.math.BigDecimal;

public record DepartmentStat(
        Long id,
        String name,
        long employeeCount
) {
}
