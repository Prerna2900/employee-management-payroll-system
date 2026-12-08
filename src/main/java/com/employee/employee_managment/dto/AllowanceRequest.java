package com.employee.employee_managment.dto;

import com.employee.employee_managment.entity.AllowanceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AllowanceRequest(
        @NotBlank(message = "Allowance name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.0", message = "Amount cannot be negative")
        BigDecimal amount,

        AllowanceType type
) {
}
