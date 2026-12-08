package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.AllowanceRequest;
import com.employee.employee_managment.dto.AllowanceResponse;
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
@RequestMapping("/api/employees/{employeeId}/allowances")
@RequiredArgsConstructor
public class AllowanceController {

    private final SalaryComponentService salaryComponentService;

    @GetMapping
    public List<AllowanceResponse> findAll(@PathVariable Long employeeId) {
        return salaryComponentService.listAllowances(employeeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AllowanceResponse create(@PathVariable Long employeeId,
                                    @Valid @RequestBody AllowanceRequest request) {
        return salaryComponentService.addAllowance(employeeId, request);
    }

    @PutMapping("/{allowanceId}")
    public AllowanceResponse update(@PathVariable Long employeeId, @PathVariable Long allowanceId,
                                    @Valid @RequestBody AllowanceRequest request) {
        return salaryComponentService.updateAllowance(employeeId, allowanceId, request);
    }

    @DeleteMapping("/{allowanceId}")
    public MessageResponse delete(@PathVariable Long employeeId, @PathVariable Long allowanceId) {
        salaryComponentService.deleteAllowance(employeeId, allowanceId);
        return new MessageResponse("Allowance removed successfully");
    }
}
