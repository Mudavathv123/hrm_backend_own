package com.hrms.hrm.repository;

import com.hrms.hrm.model.Department;
import com.hrms.hrm.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Employee findByEmail(String email);

    List<Employee> findByDepartment(Department department);

    List<Employee> findAllByIsActiveTrue();

    List<Employee> findAllByIsActiveFalse();

    boolean existsByEmployeeId(String employeeId);

    @Query("""
            SELECT e FROM Employee e
            WHERE e.isActive = true
            AND e.dateOfBirth IS NOT NULL
            AND EXTRACT(MONTH FROM e.dateOfBirth) = :month
            """)
    List<Employee> findBirthdaysByMonth(@Param("month") int month);

    @Query("""
            SELECT COUNT(e) FROM Employee e
            WHERE e.isActive = true
            AND e.dateOfBirth IS NOT NULL
            AND EXTRACT(MONTH FROM e.dateOfBirth) = :month
            """)
    Long countBirthdaysByMonth(@Param("month") int month);

}
