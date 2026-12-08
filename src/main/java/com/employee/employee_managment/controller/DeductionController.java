package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.DeductionRequest;
import com.employee.employee_managment.dto.DeductionResponse;
import com.employee.employee_managment.dto.MessageResponse;
import com.employee.employee_managment.service.SalaryComponentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees/{employeeId}/deductions")
@RequiredArgsConstructor
public class DeductionController {

    private final SalaryComponentService salaryComponentService;

    @GetMapping
    public List<DeductionResponse> findAll(@PathVariable Long employeeId) {
        return salaryComponentService.listDeductions(employeeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeductionResponse create(@PathVariable Long employeeId,
                                    @Valid @RequestBody DeductionRequest request) {
        return salaryComponentService.addDeduction(employeeId, request);
    }

    @PutMapping("/{deductionId}")
    public DeductionResponse update(@PathVariable Long employeeId, @PathVariable Long deductionId,
                                    @Valid @RequestBody DeductionRequest request) {
        return salaryComponentService.updateDeduction(employeeId, deductionId, request);
    }

    @DeleteMapping("/{deductionId}")
    public MessageResponse delete(@PathVariable Long employeeId, @PathVariable Long deductionId) {
        salaryComponentService.deleteDeduction(employeeId, deductionId);
        return new MessageResponse("Deduction removed successfully");
    }
}
