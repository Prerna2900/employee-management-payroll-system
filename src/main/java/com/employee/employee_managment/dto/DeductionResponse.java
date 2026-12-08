package com.employee.employee_managment.dto;

import java.math.BigDecimal;

public record DeductionResponse(
        Long id,
        Long employeeId,
        String name,
        BigDecimal amount
) {
}
