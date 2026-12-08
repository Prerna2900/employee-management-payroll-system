package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.SettingsDto;
import com.employee.employee_managment.service.SettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping
    public SettingsDto getSettings() {
        return settingsService.get();
    }

    @PutMapping
    public SettingsDto updateSettings(@Valid @RequestBody SettingsDto request) {
        return settingsService.update(request);
    }
}
