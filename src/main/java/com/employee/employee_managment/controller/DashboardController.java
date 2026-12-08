package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.AnnualExpenseReport;
import com.employee.employee_managment.dto.DashboardSummary;
import com.employee.employee_managment.dto.MonthlyExpensePoint;
import com.employee.employee_managment.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public DashboardSummary getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/payroll-statistics")
    public AnnualExpenseReport getPayrollStatistics() {
        int year = Year.now().getValue();
        List<MonthlyExpensePoint> months = dashboardService.getMonthlyExpenses(year);
        BigDecimal totalGross = months.stream().map(MonthlyExpensePoint::gross)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNet = months.stream().map(MonthlyExpensePoint::net)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long payrollCount = months.stream().mapToLong(MonthlyExpensePoint::payrollCount).sum();
        return new AnnualExpenseReport(year, months, totalGross, totalNet, payrollCount);
    }
}
