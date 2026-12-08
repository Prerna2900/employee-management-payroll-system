package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.AllowanceRequest;
import com.employee.employee_managment.dto.AllowanceResponse;
import com.employee.employee_managment.dto.DeductionRequest;
import com.employee.employee_managment.dto.DeductionResponse;
import com.employee.employee_managment.entity.Allowance;
import com.employee.employee_managment.entity.AllowanceType;
import com.employee.employee_managment.entity.Deduction;
import com.employee.employee_managment.entity.Employee;
import com.employee.employee_managment.exception.ResourceNotFoundException;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.AllowanceRepository;
import com.employee.employee_managment.repository.DeductionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaryComponentService {

    private final EmployeeService employeeService;
    private final AllowanceRepository allowanceRepository;
    private final DeductionRepository deductionRepository;

    @Transactional(readOnly = true)
    public List<AllowanceResponse> listAllowances(Long employeeId) {
        employeeService.getEntity(employeeId);
        return allowanceRepository.findByEmployeeIdOrderByTypeAscNameAsc(employeeId).stream()
                .map(DtoMapper::toAllowance).toList();
    }

    @Transactional
    public AllowanceResponse addAllowance(Long employeeId, AllowanceRequest request) {
        Employee employee = employeeService.getEntity(employeeId);
        Allowance allowance = new Allowance();
        allowance.setEmployee(employee);
        allowance.setName(request.name().trim());
        allowance.setAmount(request.amount());
        allowance.setType(request.type() == null ? AllowanceType.ALLOWANCE : request.type());
        return DtoMapper.toAllowance(allowanceRepository.save(allowance));
    }

    @Transactional
    public AllowanceResponse updateAllowance(Long employeeId, Long allowanceId, AllowanceRequest request) {
        Allowance allowance = allowanceRepository.findByIdAndEmployeeId(allowanceId, employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Allowance not found with id " + allowanceId));
        allowance.setName(request.name().trim());
        allowance.setAmount(request.amount());
        if (request.type() != null) {
            allowance.setType(request.type());
        }
        return DtoMapper.toAllowance(allowanceRepository.save(allowance));
    }

    @Transactional
    public void deleteAllowance(Long employeeId, Long allowanceId) {
        Allowance allowance = allowanceRepository.findByIdAndEmployeeId(allowanceId, employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Allowance not found with id " + allowanceId));
        allowanceRepository.delete(allowance);
    }

    @Transactional(readOnly = true)
    public List<DeductionResponse> listDeductions(Long employeeId) {
        employeeService.getEntity(employeeId);
        return deductionRepository.findByEmployeeIdOrderByNameAsc(employeeId).stream()
                .map(DtoMapper::toDeduction).toList();
    }

    @Transactional
    public DeductionResponse addDeduction(Long employeeId, DeductionRequest request) {
        Employee employee = employeeService.getEntity(employeeId);
        Deduction deduction = new Deduction();
        deduction.setEmployee(employee);
        deduction.setName(request.name().trim());
        deduction.setAmount(request.amount());
        return DtoMapper.toDeduction(deductionRepository.save(deduction));
    }

    @Transactional
    public DeductionResponse updateDeduction(Long employeeId, Long deductionId, DeductionRequest request) {
        Deduction deduction = deductionRepository.findByIdAndEmployeeId(deductionId, employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Deduction not found with id " + deductionId));
        deduction.setName(request.name().trim());
        deduction.setAmount(request.amount());
        return DtoMapper.toDeduction(deductionRepository.save(deduction));
    }

    @Transactional
    public void deleteDeduction(Long employeeId, Long deductionId) {
        Deduction deduction = deductionRepository.findByIdAndEmployeeId(deductionId, employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Deduction not found with id " + deductionId));
        deductionRepository.delete(deduction);
    }
}
