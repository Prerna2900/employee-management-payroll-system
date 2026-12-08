package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.SettingsDto;
import com.employee.employee_managment.entity.CompanySettings;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.CompanySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private static final long SETTINGS_ID = 1L;

    private final CompanySettingsRepository settingsRepository;

    @Transactional
    public CompanySettings getEntity() {
        return settingsRepository.findById(SETTINGS_ID).orElseGet(this::createDefaults);
    }

    @Transactional(readOnly = true)
    public SettingsDto get() {
        return DtoMapper.toSettings(settingsRepository.findById(SETTINGS_ID).orElseGet(this::defaults));
    }

    @Transactional
    public SettingsDto update(SettingsDto dto) {
        CompanySettings settings = settingsRepository.findById(SETTINGS_ID).orElseGet(this::defaults);
        settings.setCompanyName(dto.companyName().trim());
        settings.setCompanyEmail(trimToNull(dto.companyEmail()));
        settings.setCompanyPhone(trimToNull(dto.companyPhone()));
        settings.setCompanyAddress(trimToNull(dto.companyAddress()));
        settings.setCurrencyCode(dto.currencyCode().trim().toUpperCase());
        settings.setCurrencySymbol(dto.currencySymbol().trim());
        settings.setTaxRate(dto.taxRate());
        settings.setPayDay(dto.payDay());
        settings.setUpdatedAt(LocalDateTime.now());
        return DtoMapper.toSettings(settingsRepository.save(settings));
    }

    private CompanySettings createDefaults() {
        return settingsRepository.save(defaults());
    }

    private CompanySettings defaults() {
        CompanySettings settings = new CompanySettings();
        settings.setId(SETTINGS_ID);
        settings.setCompanyName("Nexus Technologies Pvt. Ltd.");
        settings.setCompanyEmail("payroll@nexustech.example");
        settings.setCompanyPhone("+91 98765 43210");
        settings.setCompanyAddress("4th Floor, Tech Park, Outer Ring Road, Bengaluru, Karnataka 560103");
        settings.setCurrencyCode("INR");
        settings.setCurrencySymbol("₹");
        settings.setTaxRate(new BigDecimal("10.00"));
        settings.setPayDay(28);
        settings.setUpdatedAt(LocalDateTime.now());
        return settings;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
