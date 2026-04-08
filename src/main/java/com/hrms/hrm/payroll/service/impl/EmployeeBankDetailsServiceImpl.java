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


    @Override
    public EmployeeBankDetails updateBankDetails(UUID employeeId, EmployeeBankDetails request) {

        EmployeeBankDetails existing = bankRepo.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank details not found"));

        existing.setBankName(request.getBankName());
        existing.setAccountNumber(request.getAccountNumber());
        existing.setIfscCode(request.getIfscCode());
        existing.setBranch(request.getBranch());
        existing.setUan(request.getUan());
        existing.setPan(request.getPan());

        // existing.setApprovalStatus("PENDING");

        return bankRepo.save(existing);
    }
}