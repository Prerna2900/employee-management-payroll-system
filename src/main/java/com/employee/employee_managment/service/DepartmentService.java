package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.DepartmentRequest;
import com.employee.employee_managment.dto.DepartmentResponse;
import com.employee.employee_managment.entity.Department;
import com.employee.employee_managment.exception.BadRequestException;
import com.employee.employee_managment.exception.DuplicateResourceException;
import com.employee.employee_managment.exception.ResourceNotFoundException;
import com.employee.employee_managment.mapper.DtoMapper;
import com.employee.employee_managment.repository.DepartmentRepository;
import com.employee.employee_managment.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAllByOrderByNameAsc().stream()
                .map(department -> DtoMapper.toDepartment(department,
                        employeeRepository.countByDepartmentId(department.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        Department department = getEntity(id);
        return DtoMapper.toDepartment(department, employeeRepository.countByDepartmentId(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("A department named '" + name + "' already exists");
        }
        Department department = new Department();
        apply(department, request);
        Department saved = departmentRepository.save(department);
        return DtoMapper.toDepartment(saved, 0);
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = getEntity(id);
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("A department named '" + name + "' already exists");
        }
        apply(department, request);
        Department saved = departmentRepository.save(department);
        return DtoMapper.toDepartment(saved, employeeRepository.countByDepartmentId(id));
    }

    @Transactional
    public void delete(Long id) {
        Department department = getEntity(id);
        long employees = employeeRepository.countByDepartmentId(id);
        if (employees > 0) {
            throw new BadRequestException("Cannot delete '" + department.getName() + "' because it still has "
                    + employees + " employee(s). Move them to another department first.");
        }
        departmentRepository.delete(department);
    }

    private Department getEntity(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
    }

    private void apply(Department department, DepartmentRequest request) {
        department.setName(request.name().trim());
        department.setDescription(request.description() == null ? null : request.description().trim());
    }
}
