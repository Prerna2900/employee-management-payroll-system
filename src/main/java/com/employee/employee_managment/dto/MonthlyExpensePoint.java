package com.employee.employee_managment.dto;

import java.math.BigDecimal;

public record MonthlyExpensePoint(
        int month,
        int year,
        String label,
        BigDecimal gross,
        BigDecimal net,
        long payrollCount
) {
}
