package com.employee.employee_managment.repository;

import com.employee.employee_managment.entity.Payroll;
import com.employee.employee_managment.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    interface MonthlyPayrollTotal {
        Integer getPayMonth();

        BigDecimal getGrossTotal();

        BigDecimal getNetTotal();

        Long getPayrollCount();
    }

    @Query("""
            select p from Payroll p join p.employee e join e.department d
            where (:month is null or p.payMonth = :month)
              and (:year is null or p.payYear = :year)
              and (:status is null or p.paymentStatus = :status)
              and (:departmentId is null or d.id = :departmentId)
              and (:employeeId is null or e.id = :employeeId)
              and (:q is null
                   or lower(concat(e.firstName, ' ', e.lastName)) like lower(concat('%', :q, '%'))
                   or lower(e.employeeCode) like lower(concat('%', :q, '%')))
            """)
    Page<Payroll> search(@Param("month") Integer month,
                         @Param("year") Integer year,
                         @Param("status") PaymentStatus status,
                         @Param("departmentId") Long departmentId,
                         @Param("employeeId") Long employeeId,
                         @Param("q") String q,
                         Pageable pageable);

    boolean existsByEmployeeIdAndPayMonthAndPayYear(Long employeeId, int payMonth, int payYear);

    Optional<Payroll> findByEmployeeIdAndPayMonthAndPayYear(Long employeeId, int payMonth, int payYear);

    List<Payroll> findByEmployeeIdOrderByPayYearDescPayMonthDesc(Long employeeId);

    List<Payroll> findByPayYearAndPayMonthOrderByEmployeeFirstNameAsc(int payYear, int payMonth);

    List<Payroll> findTop6ByOrderByGeneratedAtDesc();

    List<Payroll> findByPaymentStatusOrderByPayYearDescPayMonthDesc(PaymentStatus status);

    long countByPaymentStatus(PaymentStatus status);

    void deleteByEmployeeId(Long employeeId);

    @Query("select coalesce(sum(p.netSalary), 0) from Payroll p where p.paymentStatus = :status")
    BigDecimal sumNetByStatus(@Param("status") PaymentStatus status);

    @Query("select coalesce(sum(p.netSalary), 0) from Payroll p where p.payYear = :year and p.payMonth = :month")
    BigDecimal sumNetByPeriod(@Param("year") int year, @Param("month") int month);

    @Query("""
            select coalesce(sum(p.netSalary), 0) from Payroll p
            where p.payYear = :year and p.payMonth = :month and p.paymentStatus = com.employee.employee_managment.entity.PaymentStatus.PAID
            """)
    BigDecimal sumPaidNetByPeriod(@Param("year") int year, @Param("month") int month);

    @Query("""
            select p.payMonth as payMonth,
                   coalesce(sum(p.grossSalary), 0) as grossTotal,
                   coalesce(sum(p.netSalary), 0) as netTotal,
                   count(p) as payrollCount
            from Payroll p
            where p.payYear = :year
            group by p.payMonth
            order by p.payMonth
            """)
    List<MonthlyPayrollTotal> findMonthlyTotals(@Param("year") int year);
}
