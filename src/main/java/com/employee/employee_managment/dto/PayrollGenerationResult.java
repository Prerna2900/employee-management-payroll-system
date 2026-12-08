package com.employee.employee_managment.dto;

import java.util.List;

public record PayrollGenerationResult(
        int generated,
        int skipped,
        List<String> skippedEmployees,
        List<PayrollResponse> payrolls
) {
}
