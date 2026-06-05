package com.hrms.hrm.repository;

import com.hrms.hrm.model.Attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

        // JOIN FETCH employee to load in one query
        @Query("SELECT a FROM Attendance a JOIN FETCH a.employee WHERE a.employee.id = :employeeId")
        List<Attendance> findByEmployeeId(@Param("employeeId") UUID employeeId);

        // JOIN FETCH employee for date-based list
        @Query("SELECT a FROM Attendance a JOIN FETCH a.employee WHERE a.date = :date")
        List<Attendance> findByDate(@Param("date") LocalDate date);

        boolean existsByEmployeeIdAndDate(UUID employeeId, LocalDate date);

        // JOIN FETCH employee â€” avoids N extra queries for each row
        @Query("SELECT a FROM Attendance a JOIN FETCH a.employee " +
               "WHERE a.date = :date AND a.checkInTime IS NOT NULL AND a.checkOutTime IS NULL")
        List<Attendance> findByDateAndCheckedInWithoutCheckout(@Param("date") LocalDate date);

        // JOIN FETCH employee for ordered list
        @Query("SELECT a FROM Attendance a JOIN FETCH a.employee " +
               "WHERE a.date <= :date ORDER BY a.date DESC")
        List<Attendance> findByDateLessThanEqualOrderByDateDesc(@Param("date") LocalDate date);

        Optional<Attendance> findByEmployeeIdAndDate(UUID employeeId, LocalDate date);

        Optional<Attendance> findFirstByEmployeeIdAndDate(UUID employeeId, LocalDate date);

        // JOIN FETCH employee for date-range list
        @Query("SELECT a FROM Attendance a JOIN FETCH a.employee e " +
               "WHERE e.id = :employeeId AND a.date BETWEEN :startDate AND :endDate")
        List<Attendance> findByEmployee_IdAndDateBetween(
                        @Param("employeeId") UUID employeeId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        // Paginated â€” JOIN FETCH not allowed with pagination,
        // employee is LAZY and only loaded when actually accessed
        Page<Attendance> findByEmployee_IdAndDateBetween(
                        UUID employeeId,
                        LocalDate start,
                        LocalDate end,
                        Pageable pageable);

        Optional<Attendance> findTopByEmployeeIdAndDateBeforeOrderByDateDesc(
                        UUID employeeId,
                        LocalDate date);

        // JOIN FETCH employee
        @Query("""
                            SELECT a
                            FROM Attendance a
                            JOIN FETCH a.employee
                            WHERE a.date = (
                                SELECT MAX(a2.date)
                                FROM Attendance a2
                                WHERE a2.employee.id = a.employee.id
                                AND a2.date < :date
                            )
                        """)
        List<Attendance> findLatestAttendancePerEmployeeBefore(@Param("date") LocalDate date);

        @Query("""
                            SELECT COUNT(a)
                            FROM Attendance a
                            WHERE a.employee.id = :employeeId
                              AND a.status IN ('PRESENT', 'ONLINE', 'HALF_DAY', 'HALF_DAY_BOTH')
                              AND MONTH(a.date) = :month
                              AND YEAR(a.date) = :year
                        """)
        int countPresentDays(
                        @Param("employeeId") UUID employeeId,
                        @Param("month") int month,
                        @Param("year") int year);

        // JOIN FETCH employee for weekly attendance
        @Query("SELECT a FROM Attendance a JOIN FETCH a.employee " +
               "WHERE a.employee.id = :employeeId AND a.date BETWEEN :start AND :end")
        List<Attendance> findWeeklyAttendance(
                        @Param("employeeId") UUID employeeId,
                        @Param("start") LocalDate start,
                        @Param("end") LocalDate end);


        List<Attendance> findByEmployeeIdAndDateAfter(UUID employeeId, LocalDate date);

        List<Attendance> findByDateAndStatus(LocalDate date, Attendance.AttendanceStatus status);

}
