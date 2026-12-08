package com.employee.employee_managment.dto;

import java.time.LocalDateTime;

public record DepartmentResponse(
        Long id,
        String name,
        String description,
        long employeeCount,
        LocalDateTime createdAt
) {
}
