package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.EmployeeDetailResponse;
import com.employee.employee_managment.dto.EmployeeRequest;
import com.employee.employee_managment.dto.EmployeeResponse;
import com.employee.employee_managment.dto.MessageResponse;
import com.employee.employee_managment.entity.EmploymentStatus;
import com.employee.employee_managment.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public Page<EmployeeResponse> findPage(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) EmploymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return employeeService.findPage(q, departmentId, status, page, size, sortBy, direction);
    }

    @GetMapping("/all")
    public List<EmployeeResponse> findAll(@RequestParam(required = false) String status) {
        return employeeService.findAll(status);
    }

    @GetMapping("/{id}")
    public EmployeeDetailResponse findById(@PathVariable Long id) {
        return employeeService.findDetail(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        employeeService.delete(id);
        return new MessageResponse("Employee deleted successfully");
    }
}
