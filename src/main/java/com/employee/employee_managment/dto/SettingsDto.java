package com.employee.employee_managment.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SettingsDto(
        Long id,

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name must be at most 150 characters")
        String companyName,

        @Email(message = "Enter a valid company email")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String companyEmail,

        @Size(max = 30, message = "Phone must be at most 30 characters")
        String companyPhone,

        @Size(max = 500, message = "Address must be at most 500 characters")
        String companyAddress,

        @NotBlank(message = "Currency code is required")
        @Size(min = 3, max = 3, message = "Currency code must be 3 letters (e.g. INR)")
        String currencyCode,

        @NotBlank(message = "Currency symbol is required")
        @Size(max = 8, message = "Currency symbol must be at most 8 characters")
        String currencySymbol,

        @NotNull(message = "Tax rate is required")
        @DecimalMin(value = "0.0", message = "Tax rate cannot be negative")
        @DecimalMax(value = "100.0", message = "Tax rate cannot exceed 100%")
        BigDecimal taxRate,

        @Min(value = 1, message = "Pay day must be between 1 and 31")
        @Max(value = 31, message = "Pay day must be between 1 and 31")
        int payDay
) {
}
