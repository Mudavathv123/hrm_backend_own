package com.hrms.hrm.payroll.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.payroll.model.EmployeeBankDetails;
import com.hrms.hrm.payroll.repository.EmployeeBankDetailsRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.payroll.service.EmployeeBankDetailsService;
import com.hrms.hrm.payroll.util.MaskUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeBankDetailsServiceImpl
        implements EmployeeBankDetailsService {

    private final EmployeeBankDetailsRepository bankRepo;
    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeBankDetails addBankDetails(UUID employeeId,
            EmployeeBankDetails request) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        request.setEmployee(employee);

        return bankRepo.save(request);
    }

    @Override
    public EmployeeBankDetails getBankDetails(UUID employeeId) {

        EmployeeBankDetails bank = bankRepo.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank details not found"));

        bank.setAccountNumber(
                MaskUtil.maskAccountNumber(bank.getAccountNumber()));

        return bank;
    }
}