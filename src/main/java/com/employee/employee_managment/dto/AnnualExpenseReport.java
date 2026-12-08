package com.employee.employee_managment.dto;

import java.math.BigDecimal;
import java.util.List;

public record AnnualExpenseReport(
        int year,
        List<MonthlyExpensePoint> months,
        BigDecimal totalGross,
        BigDecimal totalNet,
        long payrollCount
) {
}
