package com.employee.employee_managment.config;

import com.employee.employee_managment.dto.AllowanceRequest;
import com.employee.employee_managment.dto.DeductionRequest;
import com.employee.employee_managment.dto.DepartmentRequest;
import com.employee.employee_managment.dto.DepartmentResponse;
import com.employee.employee_managment.dto.EmployeeRequest;
import com.employee.employee_managment.dto.EmployeeResponse;
import com.employee.employee_managment.dto.PayrollGenerateRequest;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.dto.PayrollStatusRequest;
import com.employee.employee_managment.entity.AllowanceType;
import com.employee.employee_managment.entity.EmploymentStatus;
import com.employee.employee_managment.entity.PaymentStatus;
import com.employee.employee_managment.repository.EmployeeRepository;
import com.employee.employee_managment.service.DepartmentService;
import com.employee.employee_managment.service.EmployeeService;
import com.employee.employee_managment.service.PayrollService;
import com.employee.employee_managment.service.SalaryComponentService;
import com.employee.employee_managment.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds a realistic demo company the first time the application starts.
 * Everything is written through the normal services, so the data behaves
 * exactly like records created from the UI.
 *
 * Set app.demo-data.enabled=false to skip seeding.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final SettingsService settingsService;
    private final DepartmentService departmentService;
    private final EmployeeService employeeService;
    private final SalaryComponentService salaryComponentService;
    private final PayrollService payrollService;
    private final EmployeeRepository employeeRepository;

    @Value("${app.demo-data.enabled:true}")
    private boolean enabled;

    @Override
    public void run(String... args) {
        settingsService.getEntity();
        if (!enabled) {
            return;
        }
        if (employeeRepository.count() > 0) {
            log.info("Demo data already present ({} employees) - skipping seed", employeeRepository.count());
            return;
        }
        log.info("Seeding demo payroll data...");
        seed();
        log.info("Demo data ready: {} employees, {} payroll records",
                employeeRepository.count(), payrollService.findPage(null, null, null, null, null, null,
                        0, 1, "payYear", "desc").getTotalElements());
    }

    private void seed() {
        DepartmentResponse engineering = createDepartment("Engineering", "Product engineering, platform and QA");
        DepartmentResponse hr = createDepartment("Human Resources", "People operations, hiring and culture");
        DepartmentResponse finance = createDepartment("Finance", "Accounting, payroll and compliance");
        DepartmentResponse sales = createDepartment("Sales", "Enterprise and inside sales");
        DepartmentResponse marketing = createDepartment("Marketing", "Brand, content and demand generation");
        DepartmentResponse operations = createDepartment("Operations", "Customer success and business operations");

        YearMonth now = YearMonth.now();

        List<EmployeeResponse> employees = new ArrayList<>();
        employees.add(createEmployee("Aarav", "Sharma", "aarav.sharma@nexustech.example", "+91 98450 11021",
                "Bengaluru, Karnataka", engineering, "Senior Software Engineer", LocalDate.of(2021, 4, 12),
                "145000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Priya", "Nair", "priya.nair@nexustech.example", "+91 98450 11022",
                "Kochi, Kerala", hr, "HR Manager", LocalDate.of(2020, 8, 3),
                "98000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Rohan", "Mehta", "rohan.mehta@nexustech.example", "+91 98450 11023",
                "Pune, Maharashtra", finance, "Finance Lead", LocalDate.of(2019, 11, 18),
                "118000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Ananya", "Iyer", "ananya.iyer@nexustech.example", "+91 98450 11024",
                "Chennai, Tamil Nadu", engineering, "Frontend Engineer", LocalDate.of(2022, 2, 7),
                "92000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Vikram", "Rao", "vikram.rao@nexustech.example", "+91 98450 11025",
                "Hyderabad, Telangana", sales, "Account Executive", LocalDate.of(2022, 6, 20),
                "76000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Sneha", "Kulkarni", "sneha.kulkarni@nexustech.example", "+91 98450 11026",
                "Mumbai, Maharashtra", marketing, "Content Strategist", LocalDate.of(2023, 1, 9),
                "68000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Arjun", "Reddy", "arjun.reddy@nexustech.example", "+91 98450 11027",
                "Hyderabad, Telangana", engineering, "DevOps Engineer", LocalDate.of(2021, 9, 13),
                "108000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Kavya", "Menon", "kavya.menon@nexustech.example", "+91 98450 11028",
                "Bengaluru, Karnataka", operations, "Operations Manager", LocalDate.of(2020, 3, 2),
                "88000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Siddharth", "Joshi", "siddharth.joshi@nexustech.example", "+91 98450 11029",
                "Pune, Maharashtra", sales, "Sales Development Rep", now.minusMonths(1).atDay(14),
                "52000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Neha", "Gupta", "neha.gupta@nexustech.example", "+91 98450 11030",
                "Delhi, NCR", marketing, "Performance Marketer", LocalDate.of(2023, 7, 24),
                "64000", EmploymentStatus.ON_LEAVE));
        employees.add(createEmployee("Manish", "Verma", "manish.verma@nexustech.example", "+91 98450 11031",
                "Noida, Uttar Pradesh", operations, "Support Specialist", LocalDate.of(2024, 2, 5),
                "46000", EmploymentStatus.ACTIVE));
        employees.add(createEmployee("Divya", "Pillai", "divya.pillai@nexustech.example", "+91 98450 11032",
                "Kochi, Kerala", finance, "Payroll Analyst", now.atDay(3),
                "58000", EmploymentStatus.ACTIVE));

        for (EmployeeResponse employee : employees) {
            BigDecimal basic = employee.basicSalary();
            salaryComponentService.addAllowance(employee.id(), new AllowanceRequest(
                    "House Rent Allowance", percent(basic, "18"), AllowanceType.ALLOWANCE));
            salaryComponentService.addAllowance(employee.id(), new AllowanceRequest(
                    "Transport Allowance", new BigDecimal("3000.00"), AllowanceType.ALLOWANCE));
            salaryComponentService.addAllowance(employee.id(), new AllowanceRequest(
                    "Medical Allowance", new BigDecimal("2500.00"), AllowanceType.ALLOWANCE));
            salaryComponentService.addAllowance(employee.id(), new AllowanceRequest(
                    "Special Allowance", percent(basic, "8"), AllowanceType.ALLOWANCE));
            salaryComponentService.addDeduction(employee.id(), new DeductionRequest(
                    "Provident Fund", percent(basic, "12")));
            salaryComponentService.addDeduction(employee.id(), new DeductionRequest(
                    "Professional Tax", new BigDecimal("200.00")));
        }

        // A few employees receive a monthly performance bonus.
        salaryComponentService.addAllowance(employees.get(0).id(), new AllowanceRequest(
                "Performance Bonus", new BigDecimal("12000.00"), AllowanceType.BONUS));
        salaryComponentService.addAllowance(employees.get(3).id(), new AllowanceRequest(
                "Performance Bonus", new BigDecimal("8000.00"), AllowanceType.BONUS));
        salaryComponentService.addAllowance(employees.get(6).id(), new AllowanceRequest(
                "On-call Bonus", new BigDecimal("6000.00"), AllowanceType.BONUS));

        // Six months of payroll history. Older months are paid, the current month is pending.
        for (int monthsBack = 5; monthsBack >= 0; monthsBack--) {
            YearMonth period = now.minusMonths(monthsBack);
            boolean currentMonth = monthsBack == 0;
            for (int index = 0; index < employees.size(); index++) {
                EmployeeResponse employee = employees.get(index);
                if (employee.employmentStatus() == EmploymentStatus.TERMINATED) {
                    continue;
                }
                PayrollResponse payroll = payrollService.generate(new PayrollGenerateRequest(
                        employee.id(), period.getMonthValue(), period.getYear()));
                boolean paid = !currentMonth || index % 3 == 0;
                if (paid) {
                    LocalDate paymentDate = currentMonth
                            ? LocalDate.now()
                            : period.atDay(Math.min(28, period.lengthOfMonth()));
                    payrollService.updateStatus(payroll.id(), new PayrollStatusRequest(
                            PaymentStatus.PAID, paymentDate));
                }
            }
        }
    }

    private DepartmentResponse createDepartment(String name, String description) {
        return departmentService.findAll().stream()
                .filter(existing -> existing.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> departmentService.create(new DepartmentRequest(name, description)));
    }

    private EmployeeResponse createEmployee(String firstName, String lastName, String email, String phone,
                                            String address, DepartmentResponse department, String designation,
                                            LocalDate joiningDate, String basicSalary,
                                            EmploymentStatus status) {
        return employeeService.create(new EmployeeRequest(
                firstName,
                lastName,
                email,
                phone,
                address,
                department.id(),
                designation,
                joiningDate,
                new BigDecimal(basicSalary),
                status
        ));
    }

    private BigDecimal percent(BigDecimal base, String percentage) {
        return base.multiply(new BigDecimal(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
