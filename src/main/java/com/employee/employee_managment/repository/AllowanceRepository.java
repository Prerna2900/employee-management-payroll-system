package com.employee.employee_managment.repository;

import com.employee.employee_managment.entity.Allowance;
import com.employee.employee_managment.entity.AllowanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AllowanceRepository extends JpaRepository<Allowance, Long> {

    List<Allowance> findByEmployeeIdOrderByTypeAscNameAsc(Long employeeId);

    Optional<Allowance> findByIdAndEmployeeId(Long id, Long employeeId);

    void deleteByEmployeeId(Long employeeId);

    @Query("select coalesce(sum(a.amount), 0) from Allowance a where a.employee.id = :employeeId and a.type = :type")
    BigDecimal sumAmountByEmployeeAndType(@Param("employeeId") Long employeeId,
                                          @Param("type") AllowanceType type);

    @Query("select coalesce(sum(a.amount), 0) from Allowance a where a.employee.id = :employeeId")
    BigDecimal sumAmountByEmployee(@Param("employeeId") Long employeeId);
}
