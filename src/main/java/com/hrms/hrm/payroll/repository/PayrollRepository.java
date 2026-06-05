package com.hrms.hrm.payroll.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.payroll.model.Payroll;
import com.hrms.hrm.payroll.model.Payroll.PayrollStatus;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, UUID> {

    Optional<Payroll> findByEmployeeIdAndMonthAndYear(UUID employeeId, int month, int year);

    @Query("SELECT COALESCE(SUM(p.netSalary), 0) FROM Payroll p WHERE p.month = :month AND p.year = :year")
    BigDecimal getTotalSalaryPaid(@Param("month") int month, @Param("year") int year);

    long countByStatus(Payroll.PayrollStatus string);

<<<<<<< HEAD
    // JOIN FETCH approvedBy so no extra SELECT per row
    @Query("SELECT p FROM Payroll p LEFT JOIN FETCH p.approvedBy WHERE p.employeeId = :employeeId")
    List<Payroll> findByEmployeeId(@Param("employeeId") UUID employeeId);

    // JOIN FETCH approvedBy
    @Query("SELECT p FROM Payroll p LEFT JOIN FETCH p.approvedBy WHERE p.status = :status")
    List<Payroll> findByStatus(@Param("status") PayrollStatus status);
=======
    List<Payroll> findByEmployeeId(UUID employeeId);

    List<Payroll> findByStatus(PayrollStatus status);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    Page<Payroll> findAll(Pageable pageable);

    Page<Payroll> findByStatus(Payroll.PayrollStatus status, Pageable pageable);

<<<<<<< HEAD
    // JOIN FETCH approvedBy
    @Query("""
                SELECT p FROM Payroll p
                LEFT JOIN FETCH p.approvedBy
=======
    @Query("""
                SELECT p
                FROM Payroll p
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                WHERE p.year = :year
            """)
    List<Payroll> findByYear(@Param("year") int year);

    List<Payroll> findByEmployeeIdAndYear(UUID employeeId, int year);

<<<<<<< HEAD
    @Query("""
SELECT COALESCE(SUM(p.basicSalary),0)
FROM Payroll p
WHERE p.employeeId = :employeeId
AND p.year = :year
AND p.month <= :month
""")
    BigDecimal getBasicYTD(UUID employeeId, int year, int month);

    @Query("""
SELECT COALESCE(SUM(p.hra),0)
FROM Payroll p
WHERE p.employeeId = :employeeId
AND p.year = :year
AND p.month <= :month
""")
    BigDecimal getHraYTD(UUID employeeId, int year, int month);

    @Query("""
SELECT COALESCE(SUM(p.allowance),0)
FROM Payroll p
WHERE p.employeeId = :employeeId
AND p.year = :year
AND p.month <= :month
""")
    BigDecimal getAllowanceYTD(UUID employeeId, int year, int month);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

}
