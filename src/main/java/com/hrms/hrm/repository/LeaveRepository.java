package com.hrms.hrm.repository;

<<<<<<< HEAD
import com.hrms.hrm.model.Holiday;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.model.Leave;
import com.hrms.hrm.model.Leave.LeaveStatus;
import com.hrms.hrm.model.Leave.LeaveType;

import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, UUID> {

<<<<<<< HEAD
  // JOIN FETCH employee so all leave rows + their employees load in one query
  @Query("SELECT l FROM Leave l JOIN FETCH l.employee WHERE l.employee.id = :employeeId " +
         "ORDER BY l.appliedOn DESC")
  List<Leave> findByEmployeeId(@Param("employeeId") UUID employeeId,
                               org.springframework.data.domain.Sort sort);

  // JOIN FETCH employee so each status-filtered leave doesn't re-query employee
  @Query("SELECT l FROM Leave l JOIN FETCH l.employee WHERE l.status = :status " +
         "ORDER BY l.appliedOn DESC")
  List<Leave> findByStatus(@Param("status") Leave.LeaveStatus status,
                           org.springframework.data.domain.Sort sort);
=======
  List<Leave> findByEmployeeId(UUID employeeId, org.springframework.data.domain.Sort sort);

  List<Leave> findByStatus(Leave.LeaveStatus status, org.springframework.data.domain.Sort sort);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

  List<Leave> findByEmployeeIdAndStatus(UUID employeeId, LeaveStatus status);

  @Query("""
          SELECT COALESCE(SUM(l.days), 0)
          FROM Leave l
          WHERE l.employee.id = :employeeId
            AND l.leaveType = :leaveType
            AND l.status = :status
            AND l.startDate <= :monthEnd
            AND l.endDate >= :monthStart
      """)
  int countUnpaidLeaveDays(
      @Param("employeeId") UUID employeeId,
      @Param("leaveType") LeaveType leaveType,
      @Param("status") LeaveStatus status,
      @Param("monthStart") LocalDate monthStart,
      @Param("monthEnd") LocalDate monthEnd);

  @Query("""
      SELECT COALESCE(SUM(l.days), 0)
      FROM Leave l
      WHERE l.employee.id = :employeeId
        AND l.leaveType = :leaveType
        AND l.status = :status
        AND l.startDate <= :endDate
        AND l.endDate >= :startDate
      """)
  int sumLeaveDays(
      UUID employeeId,
      Leave.LeaveType leaveType,
      Leave.LeaveStatus status,
      LocalDate startDate,
      LocalDate endDate);

<<<<<<< HEAD
  @Query("""
SELECT COALESCE(SUM(l.days),0)
FROM Leave l
WHERE l.employee.id = :employeeId
AND l.leaveType IN :types
AND l.status = :status
AND l.startDate >= :start
AND l.endDate <= :end
""")
  Integer sumLeaveDaysByTypes(
          UUID employeeId,
          List<Leave.LeaveType> types,
          Leave.LeaveStatus status,
          LocalDate start,
          LocalDate end);

  List<Leave> findByEmployeeIdAndLeaveTypeAndStatus(
          UUID employeeId,
          Leave.LeaveType leaveType,
          Leave.LeaveStatus status
  );

  long countByStatus(Leave.LeaveStatus status);

  long countByStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatus(
          LocalDate start,
          LocalDate end,
          Leave.LeaveStatus status
  );

  @Query("""
SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END
FROM Leave l
WHERE l.employee.id = :employeeId
AND l.status IN ('PENDING', 'APPROVED')
AND l.startDate <= :endDate
AND l.endDate >= :startDate
""")
  boolean existsByEmployeeIdAndDateRange(@Param("employeeId") UUID employeeId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

  @Query("""
SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END
FROM Leave l
WHERE l.employee.id = :employeeId
AND l.id <> :leaveId
AND l.status IN ('PENDING', 'APPROVED')
AND l.startDate <= :endDate
AND l.endDate >= :startDate
""")
  boolean existsByEmployeeIdAndDateRangeExcludingLeave(@Param("employeeId") UUID employeeId,
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate,
                                                       @Param("leaveId") UUID leaveId);


=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
