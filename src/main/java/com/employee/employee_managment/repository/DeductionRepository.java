package com.employee.employee_managment.repository;

import com.employee.employee_managment.entity.Deduction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DeductionRepository extends JpaRepository<Deduction, Long> {

    List<Deduction> findByEmployeeIdOrderByNameAsc(Long employeeId);

    Optional<Deduction> findByIdAndEmployeeId(Long id, Long employeeId);

    void deleteByEmployeeId(Long employeeId);

    @Query("select coalesce(sum(d.amount), 0) from Deduction d where d.employee.id = :employeeId")
    BigDecimal sumAmountByEmployee(@Param("employeeId") Long employeeId);
}
