package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.PayrollGenerateAllRequest;
import com.employee.employee_managment.dto.PayrollGenerateRequest;
import com.employee.employee_managment.dto.PayrollGenerationResult;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.dto.PayrollStatusRequest;
import com.employee.employee_managment.dto.PayslipResponse;
import com.employee.employee_managment.entity.Allowance;
import com.employee.employee_managment.entity.AllowanceType;
import com.employee.employee_managment.entity.CompanySettings;
import com.employee.employee_managment.entity.Deduction;
import com.employee.employee_managment.entity.Employee;
import com.employee.employee_managment.entity.EmploymentStatus;
import com.employee.employee_managment.entity.PaymentStatus;
import com.employee.employee_managment.entity.Payroll;
import com.employee.employee_managment.exception.BadRequestException;
import com.employee.employee_managment.exception.DuplicateResourceException;
import com.employee.employee_managment.exception.ResourceNotFoundException;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.AllowanceRepository;
import com.employee.employee_managment.repository.DeductionRepository;
import com.employee.employee_managment.repository.EmployeeRepository;
import com.employee.employee_managment.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "payYear", "payYear",
            "payMonth", "payMonth",
            "netSalary", "netSalary",
            "grossSalary", "grossSalary",
            "generatedAt", "generatedAt",
            "employee", "employee.firstName"
    );

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final AllowanceRepository allowanceRepository;
    private final DeductionRepository deductionRepository;
    private final SettingsService settingsService;
    private final PayslipPdfService payslipPdfService;

    @Transactional(readOnly = true)
    public Page<PayrollResponse> findPage(Integer month, Integer year, PaymentStatus status, Long departmentId,
                                          Long employeeId, String q, int page, int size,
                                          String sortBy, String direction) {
        String sortField = SORTABLE_FIELDS.getOrDefault(sortBy, "payYear");
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(sortDirection, sortField);
        if ("payYear".equals(sortField)) {
            sort = sort.and(Sort.by(sortDirection, "payMonth"));
        }
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sort);
        String query = q == null || q.isBlank() ? null : q.trim();
        return payrollRepository.search(month, year, status, departmentId, employeeId, query, pageable)
                .map(DtoMapper::toPayroll);
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> findByEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id " + employeeId);
        }
        return payrollRepository.findByEmployeeIdOrderByPayYearDescPayMonthDesc(employeeId).stream()
                .map(DtoMapper::toPayroll).toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> findByMonth(int year, int month) {
        validatePeriod(month, year);
        return payrollRepository.findByPayYearAndPayMonthOrderByEmployeeFirstNameAsc(year, month).stream()
                .map(DtoMapper::toPayroll).toList();
    }

    @Transactional(readOnly = true)
    public PayrollResponse findById(Long id) {
        return DtoMapper.toPayroll(getEntity(id));
    }

    @Transactional
    public PayrollResponse generate(PayrollGenerateRequest request) {
        validatePeriod(request.month(), request.year());
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id " + request.employeeId()));
        if (payrollRepository.existsByEmployeeIdAndPayMonthAndPayYear(
                employee.getId(), request.month(), request.year())) {
            throw new DuplicateResourceException("Payroll for " + employee.getFullName() + " for "
                    + DtoMapper.monthLabel(request.month(), request.year()) + " already exists");
        }
        Payroll payroll = buildPayroll(employee, request.month(), request.year());
        return DtoMapper.toPayroll(payrollRepository.save(payroll));
    }

    @Transactional
    public PayrollGenerationResult generateAll(PayrollGenerateAllRequest request) {
        validatePeriod(request.month(), request.year());
        List<Employee> employees = employeeRepository.findByEmploymentStatusOrderByFirstNameAsc(
                EmploymentStatus.ACTIVE);
        List<PayrollResponse> created = new ArrayList<>();
        List<String> skipped = new ArrayList<>();

        for (Employee employee : employees) {
            if (payrollRepository.existsByEmployeeIdAndPayMonthAndPayYear(
                    employee.getId(), request.month(), request.year())) {
                skipped.add(employee.getFullName());
                continue;
            }
            Payroll payroll = buildPayroll(employee, request.month(), request.year());
            created.add(DtoMapper.toPayroll(payrollRepository.save(payroll)));
        }
        return new PayrollGenerationResult(created.size(), skipped.size(), skipped, created);
    }

    @Transactional
    public PayrollResponse updateStatus(Long id, PayrollStatusRequest request) {
        Payroll payroll = getEntity(id);
        payroll.setPaymentStatus(request.status());
        if (request.status() == PaymentStatus.PAID) {
            payroll.setPaymentDate(request.paymentDate() == null ? LocalDate.now() : request.paymentDate());
        } else {
            payroll.setPaymentDate(null);
        }
        return DtoMapper.toPayroll(payrollRepository.save(payroll));
    }

    @Transactional
    public void delete(Long id) {
        payrollRepository.delete(getEntity(id));
    }

    @Transactional
    public PayslipResponse getPayslip(Long id) {
        Payroll payroll = getEntity(id);
        CompanySettings settings = settingsService.getEntity();
        List<Allowance> allowances =
                allowanceRepository.findByEmployeeIdOrderByTypeAscNameAsc(payroll.getEmployee().getId());
        List<Deduction> deductions =
                deductionRepository.findByEmployeeIdOrderByNameAsc(payroll.getEmployee().getId());
        return DtoMapper.toPayslip(payroll, settings, allowances, deductions);
    }

    @Transactional
    public byte[] getPayslipPdf(Long id) {
        return payslipPdfService.render(getPayslip(id));
    }

    private Payroll buildPayroll(Employee employee, int month, int year) {
        CompanySettings settings = settingsService.getEntity();
        List<Allowance> allowances = allowanceRepository.findByEmployeeIdOrderByTypeAscNameAsc(employee.getId());
        List<Deduction> deductions = deductionRepository.findByEmployeeIdOrderByNameAsc(employee.getId());

        BigDecimal basic = money(employee.getBasicSalary());
        BigDecimal totalAllowances = allowances.stream()
                .filter(a -> a.getType() == AllowanceType.ALLOWANCE)
                .map(Allowance::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalBonuses = allowances.stream()
                .filter(a -> a.getType() == AllowanceType.BONUS)
                .map(Allowance::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fixedDeductions = deductions.stream()
                .map(Deduction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal gross = money(basic.add(totalAllowances).add(totalBonuses));
        BigDecimal taxRate = settings.getTaxRate() == null ? BigDecimal.ZERO : settings.getTaxRate();
        BigDecimal tax = gross.multiply(taxRate).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal totalDeductions = money(fixedDeductions.add(tax));
        BigDecimal net = money(gross.subtract(totalDeductions));

        if (net.signum() < 0) {
            throw new BadRequestException("Deductions for " + employee.getFullName()
                    + " exceed the gross salary. Adjust the salary components before generating payroll.");
        }

        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setPayMonth(month);
        payroll.setPayYear(year);
        payroll.setBasicSalary(basic);
        payroll.setTotalAllowances(money(totalAllowances));
        payroll.setTotalBonuses(money(totalBonuses));
        payroll.setTaxAmount(tax);
        payroll.setTotalDeductions(totalDeductions);
        payroll.setGrossSalary(gross);
        payroll.setNetSalary(net);
        payroll.setPaymentStatus(PaymentStatus.PENDING);
        return payroll;
    }

    private Payroll getEntity(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll not found with id " + id));
    }

    private void validatePeriod(Integer month, Integer year) {
        if (month == null || month < 1 || month > 12) {
            throw new BadRequestException("Month must be between 1 and 12");
        }
        if (year == null || year < 2000 || year > 2100) {
            throw new BadRequestException("Year must be between 2000 and 2100");
        }
    }

    private BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
