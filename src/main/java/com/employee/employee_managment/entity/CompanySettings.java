package com.employee.employee_managment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Single-row table (id = 1) holding company details and payroll defaults
 * used by the dashboard, settings page and payslips.
 */
@Entity
@Table(name = "company_settings")
@Getter
@Setter
@NoArgsConstructor
public class CompanySettings {

    @Id
    private Long id = 1L;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(length = 150)
    private String companyEmail;

    @Column(length = 30)
    private String companyPhone;

    @Column(length = 500)
    private String companyAddress;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "currency_symbol", nullable = false, length = 8)
    private String currencySymbol;

    /** Example tax rate in percent. This is a configurable demo rate, not tax advice. */
    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate;

    @Column(name = "pay_day", nullable = false)
    private int payDay;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
