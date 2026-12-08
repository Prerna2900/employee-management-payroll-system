package com.employee.employee_managment.repository;

import com.employee.employee_managment.entity.Employee;
import com.employee.employee_managment.entity.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("""
            select e from Employee e join e.department d
            where (:q is null
                   or lower(e.firstName) like lower(concat('%', :q, '%'))
                   or lower(e.lastName) like lower(concat('%', :q, '%'))
                   or lower(concat(e.firstName, ' ', e.lastName)) like lower(concat('%', :q, '%'))
                   or lower(e.email) like lower(concat('%', :q, '%'))
                   or lower(e.employeeCode) like lower(concat('%', :q, '%')))
              and (:departmentId is null or d.id = :departmentId)
              and (:status is null or e.employmentStatus = :status)
            """)
    Page<Employee> search(@Param("q") String q,
                          @Param("departmentId") Long departmentId,
                          @Param("status") EmploymentStatus status,
                          Pageable pageable);

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByEmployeeCode(String employeeCode);

    @Query("select coalesce(max(e.id), 0) from Employee e")
    long findMaxId();

    boolean existsByDepartmentId(Long departmentId);

    long countByDepartmentId(Long departmentId);

    long countByEmploymentStatus(EmploymentStatus status);

    long countByJoiningDateBetween(LocalDate from, LocalDate to);

    List<Employee> findTop5ByOrderByCreatedAtDesc();

    List<Employee> findByEmploymentStatusOrderByFirstNameAsc(EmploymentStatus status);

    List<Employee> findAllByOrderByFirstNameAsc();
}
