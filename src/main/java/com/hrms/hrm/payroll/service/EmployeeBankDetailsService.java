package com.hrms.hrm.payroll.service;

import java.util.UUID;

import com.hrms.hrm.payroll.model.EmployeeBankDetails;

public interface EmployeeBankDetailsService {

    EmployeeBankDetails addBankDetails(UUID employeeId, EmployeeBankDetails request);

    EmployeeBankDetails getBankDetails(UUID employeeId);

    EmployeeBankDetails updateBankDetails(UUID employeeId, EmployeeBankDetails request);

}