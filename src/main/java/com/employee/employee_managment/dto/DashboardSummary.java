package com.employee.employee_managment.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummary(
        long totalEmployees,
        long activeEmployees,
        long totalDepartments,
        BigDecimal monthlyPayrollExpense,
        int currentMonth,
        int currentYear,
        long pendingPaymentsCount,
        BigDecimal pendingPaymentsAmount,
        long paidPayrollsCount,
        BigDecimal paidThisMonthAmount,
        long newJoinersThisMonth,
        List<DepartmentStat> departmentDistribution,
        List<MonthlyExpensePoint> monthlyExpenses,
        List<EmployeeResponse> recentEmployees,
        List<PayrollResponse> recentPayrolls
) {
}
