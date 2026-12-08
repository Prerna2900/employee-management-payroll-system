package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.AnnualExpenseReport;
import com.employee.employee_managment.dto.DepartmentStat;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.dto.SalarySummaryRow;
import com.employee.employee_managment.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/monthly-expenses")
    public AnnualExpenseReport getMonthlyExpenses(@RequestParam(required = false) Integer year) {
        int targetYear = year == null ? Year.now().getValue() : year;
        return reportService.getAnnualExpenseReport(targetYear);
    }

    @GetMapping("/department-distribution")
    public List<DepartmentStat> getDepartmentDistribution() {
        return reportService.getDepartmentDistribution();
    }

    @GetMapping("/salary-summary")
    public List<SalarySummaryRow> getSalarySummary() {
        return reportService.getSalarySummary();
    }

    @GetMapping("/pending-payments")
    public List<PayrollResponse> getPendingPayments() {
        return reportService.getPendingPayments();
    }
}
