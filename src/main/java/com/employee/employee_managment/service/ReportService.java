package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.AnnualExpenseReport;
import com.employee.employee_managment.dto.DepartmentStat;
import com.employee.employee_managment.dto.MonthlyExpensePoint;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.dto.SalarySummaryRow;
import com.employee.employee_managment.entity.AllowanceType;
import com.employee.employee_managment.entity.CompanySettings;
import com.employee.employee_managment.entity.Employee;
import com.employee.employee_managment.entity.EmploymentStatus;
import com.employee.employee_managment.entity.PaymentStatus;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.AllowanceRepository;
import com.employee.employee_managment.repository.DeductionRepository;
import com.employee.employee_managment.repository.DepartmentRepository;
import com.employee.employee_managment.repository.EmployeeRepository;
import com.employee.employee_managment.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final DashboardService dashboardService;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PayrollRepository payrollRepository;
    private final AllowanceRepository allowanceRepository;
    private final DeductionRepository deductionRepository;
    private final SettingsService settingsService;

    @Transactional(readOnly = true)
    public AnnualExpenseReport getAnnualExpenseReport(int year) {
        List<MonthlyExpensePoint> months = dashboardService.getMonthlyExpenses(year);
        BigDecimal totalGross = months.stream().map(MonthlyExpensePoint::gross)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNet = months.stream().map(MonthlyExpensePoint::net)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long payrollCount = months.stream().mapToLong(MonthlyExpensePoint::payrollCount).sum();
        return new AnnualExpenseReport(year, months, totalGross, totalNet, payrollCount);
    }

    @Transactional(readOnly = true)
    public List<DepartmentStat> getDepartmentDistribution() {
        return departmentRepository.findAllByOrderByNameAsc().stream()
                .map(department -> new DepartmentStat(department.getId(), department.getName(),
                        employeeRepository.countByDepartmentId(department.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SalarySummaryRow> getSalarySummary() {
        CompanySettings settings = settingsService.getEntity();
        BigDecimal taxRate = settings.getTaxRate() == null ? BigDecimal.ZERO : settings.getTaxRate();

        return employeeRepository.findAllByOrderByFirstNameAsc().stream()
                .filter(employee -> employee.getEmploymentStatus() != EmploymentStatus.TERMINATED)
                .map(employee -> toSalaryRow(employee, taxRate))
                .sorted(Comparator.comparing(SalarySummaryRow::employeeName))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getPendingPayments() {
        return payrollRepository.findByPaymentStatusOrderByPayYearDescPayMonthDesc(PaymentStatus.PENDING)
                .stream().map(DtoMapper::toPayroll).toList();
    }

    private SalarySummaryRow toSalaryRow(Employee employee, BigDecimal taxRate) {
        BigDecimal basic = scale(employee.getBasicSalary());
        BigDecimal allowances = scale(allowanceRepository.sumAmountByEmployeeAndType(
                employee.getId(), AllowanceType.ALLOWANCE));
        BigDecimal bonuses = scale(allowanceRepository.sumAmountByEmployeeAndType(
                employee.getId(), AllowanceType.BONUS));
        BigDecimal fixedDeductions = scale(deductionRepository.sumAmountByEmployee(employee.getId()));

        BigDecimal gross = basic.add(allowances).add(bonuses).setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = gross.multiply(taxRate).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal deductions = fixedDeductions.add(tax).setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(deductions).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new SalarySummaryRow(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getDepartment().getName(),
                employee.getDesignation(),
                basic,
                allowances,
                bonuses,
                deductions,
                gross,
                net
        );
    }

    private BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
