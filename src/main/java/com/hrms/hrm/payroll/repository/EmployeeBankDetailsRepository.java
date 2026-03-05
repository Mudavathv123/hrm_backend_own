package com.hrms.hrm.payroll.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hrms.hrm.payroll.model.EmployeeBankDetails;

public interface EmployeeBankDetailsRepository 
        extends JpaRepository<EmployeeBankDetails, Long> {

    Optional<EmployeeBankDetails> findByEmployeeId(UUID employeeId);

}