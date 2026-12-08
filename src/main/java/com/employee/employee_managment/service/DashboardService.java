package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.DashboardSummary;
import com.employee.employee_managment.dto.DepartmentStat;
import com.employee.employee_managment.dto.EmployeeResponse;
import com.employee.employee_managment.dto.MonthlyExpensePoint;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.entity.EmploymentStatus;
import com.employee.employee_managment.entity.PaymentStatus;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.DepartmentRepository;
import com.employee.employee_managment.repository.EmployeeRepository;
import com.employee.employee_managment.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PayrollRepository payrollRepository;

    @Transactional(readOnly = true)
    public DashboardSummary getSummary() {
        YearMonth now = YearMonth.now();
        LocalDate monthStart = now.atDay(1);
        LocalDate monthEnd = now.atEndOfMonth();

        long activeEmployees = employeeRepository.countByEmploymentStatus(EmploymentStatus.ACTIVE);
        BigDecimal monthlyExpense = nullToZero(payrollRepository.sumNetByPeriod(now.getYear(), now.getMonthValue()));
        BigDecimal pendingAmount = nullToZero(payrollRepository.sumNetByStatus(PaymentStatus.PENDING));
        long pendingCount = payrollRepository.countByPaymentStatus(PaymentStatus.PENDING);
        long paidCount = payrollRepository.countByPaymentStatus(PaymentStatus.PAID);
        BigDecimal paidThisMonth = nullToZero(
                payrollRepository.sumPaidNetByPeriod(now.getYear(), now.getMonthValue()));
        long newJoiners = employeeRepository.countByJoiningDateBetween(monthStart, monthEnd);

        List<DepartmentStat> departments = departmentRepository.findAllByOrderByNameAsc().stream()
                .map(department -> new DepartmentStat(department.getId(), department.getName(),
                        employeeRepository.countByDepartmentId(department.getId())))
                .toList();

        List<MonthlyExpensePoint> monthlyExpenses = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            monthlyExpenses.add(toExpensePoint(month, mapForYear(month.getYear()).get(month.getMonthValue())));
        }

        List<EmployeeResponse> recentEmployees = employeeRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(DtoMapper::toEmployee).toList();
        List<PayrollResponse> recentPayrolls = payrollRepository.findTop6ByOrderByGeneratedAtDesc().stream()
                .map(DtoMapper::toPayroll).toList();

        return new DashboardSummary(
                employeeRepository.count(),
                activeEmployees,
                departmentRepository.count(),
                monthlyExpense,
                now.getMonthValue(),
                now.getYear(),
                pendingCount,
                pendingAmount,
                paidCount,
                paidThisMonth,
                newJoiners,
                departments,
                monthlyExpenses,
                recentEmployees,
                recentPayrolls
        );
    }

    @Transactional(readOnly = true)
    public List<MonthlyExpensePoint> getMonthlyExpenses(int year) {
        Map<Integer, PayrollRepository.MonthlyPayrollTotal> totals = mapForYear(year);
        List<MonthlyExpensePoint> points = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            points.add(toExpensePoint(YearMonth.of(year, month), totals.get(month)));
        }
        return points;
    }

    private Map<Integer, PayrollRepository.MonthlyPayrollTotal> mapForYear(int year) {
        return payrollRepository.findMonthlyTotals(year).stream()
                .collect(Collectors.toMap(PayrollRepository.MonthlyPayrollTotal::getPayMonth,
                        Function.identity(), (a, b) -> a));
    }

    private MonthlyExpensePoint toExpensePoint(YearMonth month,
                                               PayrollRepository.MonthlyPayrollTotal total) {
        String label = month.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH);
        if (total == null) {
            return new MonthlyExpensePoint(month.getMonthValue(), month.getYear(), label,
                    BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }
        return new MonthlyExpensePoint(month.getMonthValue(), month.getYear(), label,
                nullToZero(total.getGrossTotal()), nullToZero(total.getNetTotal()),
                total.getPayrollCount() == null ? 0 : total.getPayrollCount());
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
