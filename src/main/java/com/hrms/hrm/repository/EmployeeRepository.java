package com.hrms.hrm.repository;

import com.hrms.hrm.model.Department;
import com.hrms.hrm.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
<<<<<<< HEAD
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

<<<<<<< HEAD
    // JOIN FETCH department so it loads in a single query
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department WHERE e.email = :email")
    Employee findByEmail(@Param("email") String email);

    // JOIN FETCH department for department-filtered list
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department WHERE e.department = :department")
    List<Employee> findByDepartment(@Param("department") Department department);

    // JOIN FETCH department in single query instead of N separate queries
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department WHERE e.isActive = true")
    List<Employee> findAllByIsActiveTrue();

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department WHERE e.isActive = false")
=======
    Employee findByEmail(String email);

    List<Employee> findByDepartment(Department department);

    List<Employee> findAllByIsActiveTrue();

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    List<Employee> findAllByIsActiveFalse();

    boolean existsByEmployeeId(String employeeId);

<<<<<<< HEAD
    @Query("""
            SELECT e FROM Employee e
            LEFT JOIN FETCH e.department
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

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
