package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.EmployeeDetailResponse;
import com.employee.employee_managment.dto.EmployeeRequest;
import com.employee.employee_managment.dto.EmployeeResponse;
import com.employee.employee_managment.entity.Allowance;
import com.employee.employee_managment.entity.AllowanceType;
import com.employee.employee_managment.entity.Deduction;
import com.employee.employee_managment.entity.Department;
import com.employee.employee_managment.entity.Employee;
import com.employee.employee_managment.entity.EmploymentStatus;
import com.employee.employee_managment.entity.Payroll;
import com.employee.employee_managment.exception.BadRequestException;
import com.employee.employee_managment.exception.DuplicateResourceException;
import com.employee.employee_managment.exception.ResourceNotFoundException;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.AllowanceRepository;
import com.employee.employee_managment.repository.DeductionRepository;
import com.employee.employee_managment.repository.DepartmentRepository;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "firstName", "firstName",
            "lastName", "lastName",
            "employeeCode", "employeeCode",
            "joiningDate", "joiningDate",
            "basicSalary", "basicSalary",
            "createdAt", "createdAt",
            "department", "department.name"
    );

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final AllowanceRepository allowanceRepository;
    private final DeductionRepository deductionRepository;
    private final PayrollRepository payrollRepository;

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> findPage(String q, Long departmentId, EmploymentStatus status,
                                           int page, int size, String sortBy, String direction) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String sortField = SORTABLE_FIELDS.getOrDefault(sortBy, "createdAt");
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortDirection, sortField));
        String query = q == null || q.isBlank() ? null : q.trim();
        return employeeRepository.search(query, departmentId, status, pageable).map(DtoMapper::toEmployee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(String status) {
        List<Employee> employees;
        if (status == null || status.isBlank()) {
            employees = employeeRepository.findAllByOrderByFirstNameAsc();
        } else {
            EmploymentStatus employmentStatus = parseStatus(status);
            employees = employeeRepository.findByEmploymentStatusOrderByFirstNameAsc(employmentStatus);
        }
        return employees.stream().map(DtoMapper::toEmployee).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeDetailResponse findDetail(Long id) {
        Employee employee = getEntity(id);
        List<Allowance> allowances = allowanceRepository.findByEmployeeIdOrderByTypeAscNameAsc(id);
        List<Deduction> deductions = deductionRepository.findByEmployeeIdOrderByNameAsc(id);
        List<Payroll> payrolls = payrollRepository.findByEmployeeIdOrderByPayYearDescPayMonthDesc(id);

        BigDecimal totalAllowances = allowances.stream()
                .filter(a -> a.getType() == AllowanceType.ALLOWANCE)
                .map(Allowance::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalBonuses = allowances.stream()
                .filter(a -> a.getType() == AllowanceType.BONUS)
                .map(Allowance::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDeductions = deductions.stream()
                .map(Deduction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal lastNetSalary = payrolls.isEmpty() ? null : payrolls.get(0).getNetSalary();

        return new EmployeeDetailResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getAddress(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                employee.getDesignation(),
                employee.getJoiningDate(),
                employee.getBasicSalary(),
                employee.getEmploymentStatus(),
                employee.getCreatedAt(),
                allowances.stream().map(DtoMapper::toAllowance).toList(),
                deductions.stream().map(DtoMapper::toDeduction).toList(),
                totalAllowances,
                totalBonuses,
                totalDeductions,
                payrolls.size(),
                lastNetSalary
        );
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        String email = request.email().trim().toLowerCase();
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An employee with email '" + email + "' already exists");
        }
        Department department = getDepartment(request.departmentId());
        Employee employee = new Employee();
        apply(employee, request, department, email);
        employee.setEmployeeCode(nextEmployeeCode());
        return DtoMapper.toEmployee(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEntity(id);
        String email = request.email().trim().toLowerCase();
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("An employee with email '" + email + "' already exists");
        }
        Department department = getDepartment(request.departmentId());
        apply(employee, request, department, email);
        return DtoMapper.toEmployee(employeeRepository.save(employee));
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = getEntity(id);
        // Remove dependent rows first so the foreign keys stay valid.
        payrollRepository.deleteByEmployeeId(id);
        allowanceRepository.deleteByEmployeeId(id);
        deductionRepository.deleteByEmployeeId(id);
        employeeRepository.delete(employee);
    }

    @Transactional(readOnly = true)
    public Employee getEntity(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + id));
    }

    public long countByStatus(EmploymentStatus status) {
        return employeeRepository.countByEmploymentStatus(status);
    }

    public long countNewJoiners(LocalDate from, LocalDate to) {
        return employeeRepository.countByJoiningDateBetween(from, to);
    }

    public List<Employee> recentEmployees(int limit) {
        return employeeRepository.findTop5ByOrderByCreatedAtDesc().stream().limit(limit).toList();
    }

    private Department getDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + departmentId));
    }

    private String nextEmployeeCode() {
        long next = employeeRepository.findMaxId() + 1;
        String code;
        do {
            code = String.format("EMP-%04d", next++);
        } while (employeeRepository.existsByEmployeeCode(code));
        return code;
    }

    private void apply(Employee employee, EmployeeRequest request, Department department, String email) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(email);
        employee.setPhone(trimToNull(request.phone()));
        employee.setAddress(trimToNull(request.address()));
        employee.setDepartment(department);
        employee.setDesignation(request.designation().trim());
        employee.setJoiningDate(request.joiningDate());
        if (request.basicSalary().signum() < 0) {
            throw new BadRequestException("Basic salary cannot be negative");
        }
        employee.setBasicSalary(request.basicSalary());
        employee.setEmploymentStatus(request.employmentStatus() == null
                ? EmploymentStatus.ACTIVE : request.employmentStatus());
    }

    private EmploymentStatus parseStatus(String status) {
        try {
            return EmploymentStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unknown employment status '" + status + "'");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
