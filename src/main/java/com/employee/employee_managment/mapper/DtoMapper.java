package com.employee.employee_managment.mapper;

import com.employee.employee_managment.dto.AllowanceResponse;
import com.employee.employee_managment.dto.DeductionResponse;
import com.employee.employee_managment.dto.DepartmentResponse;
import com.employee.employee_managment.dto.EmployeeResponse;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.dto.PayslipResponse;
import com.employee.employee_managment.dto.SettingsDto;
import com.employee.employee_managment.entity.Allowance;
import com.employee.employee_managment.entity.CompanySettings;
import com.employee.employee_managment.entity.Deduction;
import com.employee.employee_managment.entity.Department;
import com.employee.employee_managment.entity.Employee;
import com.employee.employee_managment.entity.Payroll;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Small manual mapper. Keeps entities out of the REST layer without pulling in
 * an extra mapping library.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static String monthLabel(int month, int year) {
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;
    }

    public static DepartmentResponse toDepartment(Department department, long employeeCount) {
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                employeeCount,
                department.getCreatedAt()
        );
    }

    public static EmployeeResponse toEmployee(Employee employee) {
        return new EmployeeResponse(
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
                employee.getCreatedAt()
        );
    }

    public static AllowanceResponse toAllowance(Allowance allowance) {
        return new AllowanceResponse(
                allowance.getId(),
                allowance.getEmployee().getId(),
                allowance.getName(),
                allowance.getAmount(),
                allowance.getType()
        );
    }

    public static DeductionResponse toDeduction(Deduction deduction) {
        return new DeductionResponse(
                deduction.getId(),
                deduction.getEmployee().getId(),
                deduction.getName(),
                deduction.getAmount()
        );
    }

    public static PayrollResponse toPayroll(Payroll payroll) {
        Employee employee = payroll.getEmployee();
        return new PayrollResponse(
                payroll.getId(),
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getDepartment().getName(),
                employee.getDesignation(),
                payroll.getPayMonth(),
                payroll.getPayYear(),
                monthLabel(payroll.getPayMonth(), payroll.getPayYear()),
                payroll.getBasicSalary(),
                payroll.getTotalAllowances(),
                payroll.getTotalBonuses(),
                payroll.getTaxAmount(),
                payroll.getTotalDeductions(),
                payroll.getGrossSalary(),
                payroll.getNetSalary(),
                payroll.getPaymentStatus(),
                payroll.getPaymentDate(),
                payroll.getGeneratedAt(),
                payroll.getNotes()
        );
    }

    public static PayslipResponse toPayslip(Payroll payroll, CompanySettings settings,
                                            List<Allowance> allowances, List<Deduction> deductions) {
        Employee employee = payroll.getEmployee();
        return new PayslipResponse(
                settings.getCompanyName(),
                settings.getCompanyEmail(),
                settings.getCompanyPhone(),
                settings.getCompanyAddress(),
                settings.getCurrencyCode(),
                settings.getCurrencySymbol(),
                payroll.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getDesignation(),
                employee.getDepartment().getName(),
                employee.getJoiningDate(),
                payroll.getPayMonth(),
                payroll.getPayYear(),
                monthLabel(payroll.getPayMonth(), payroll.getPayYear()),
                payroll.getBasicSalary(),
                allowances.stream().map(DtoMapper::toAllowance).toList(),
                deductions.stream().map(DtoMapper::toDeduction).toList(),
                payroll.getTotalAllowances(),
                payroll.getTotalBonuses(),
                payroll.getTaxAmount(),
                payroll.getTotalDeductions(),
                payroll.getGrossSalary(),
                payroll.getNetSalary(),
                payroll.getPaymentStatus(),
                payroll.getPaymentDate(),
                payroll.getGeneratedAt()
        );
    }

    public static SettingsDto toSettings(CompanySettings settings) {
        return new SettingsDto(
                settings.getId(),
                settings.getCompanyName(),
                settings.getCompanyEmail(),
                settings.getCompanyPhone(),
                settings.getCompanyAddress(),
                settings.getCurrencyCode(),
                settings.getCurrencySymbol(),
                settings.getTaxRate(),
                settings.getPayDay()
        );
    }
}
