package com.hrms.hrm.payroll.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
<<<<<<< HEAD
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.payroll.dto.DeductionSummaryDTO;
import com.hrms.hrm.payroll.model.PayrollDeduction;

@Repository
public interface PayrollDeductionRepository extends JpaRepository<PayrollDeduction, UUID> {

    List<PayrollDeduction> findByPayrollId(UUID payrollId);

    @Query("""
                SELECT new com.hrms.hrm.payroll.dto.DeductionSummaryDTO(
                    d.deductionType,
                    SUM(d.amount)
                )
                FROM PayrollDeduction d
                JOIN d.payroll p
                WHERE p.employeeId = :employeeId
                  AND p.year = :year
                GROUP BY d.deductionType
            """)
    List<DeductionSummaryDTO> getYearlyDeductionSummary(
            @Param("employeeId") UUID employeeId,
            @Param("year") int year);

    @Query("""
                SELECT new com.hrms.hrm.payroll.dto.DeductionSummaryDTO(
                    d.deductionType,
                    SUM(d.amount)
                )
                FROM PayrollDeduction d
                JOIN d.payroll p
                WHERE p.employeeId = :employeeId
                  AND p.month = :month
                  AND p.year = :year
                GROUP BY d.deductionType
            """)
    List<DeductionSummaryDTO> getMonthlyDeductionSummary(
            @Param("employeeId") UUID employeeId,
            @Param("month") int month,
            @Param("year") int year);

=======
import org.springframework.stereotype.Repository;

import com.hrms.hrm.payroll.model.PayrollDeduction;

@Repository
public interface PayrollDeductionRepository extends JpaRepository<PayrollDeduction, UUID>{

    List<PayrollDeduction> findByPayrollId(UUID payrollId);

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
