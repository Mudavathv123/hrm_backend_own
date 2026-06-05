
package com.hrms.hrm.repository;

import com.hrms.hrm.model.EodReport;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
<<<<<<< HEAD
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EodReportRepository extends JpaRepository<EodReport, UUID> {

<<<<<<< HEAD
    // JOIN FETCH attachments to avoid N SELECT per report
    @Query("SELECT DISTINCT r FROM EodReport r " +
           "LEFT JOIN FETCH r.attachments " +
           "WHERE r.employeeId = :employeeId")
    List<EodReport> findByEmployeeId(@Param("employeeId") String employeeId, Sort sort);

    // JOIN FETCH attachments for date-based lookup
    @Query("SELECT DISTINCT r FROM EodReport r " +
           "LEFT JOIN FETCH r.attachments " +
           "WHERE r.date = :date")
    List<EodReport> findByDate(@Param("date") LocalDate date);
=======
      List<EodReport> findByEmployeeId(String employeeId, Sort sort);

    List<EodReport> findByDate(LocalDate date);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
