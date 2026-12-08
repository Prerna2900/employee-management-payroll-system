package com.employee.employee_managment.dto;

import com.employee.employee_managment.entity.PaymentStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PayrollStatusRequest(
        @NotNull(message = "Payment status is required")
        PaymentStatus status,

        LocalDate paymentDate
) {
}
