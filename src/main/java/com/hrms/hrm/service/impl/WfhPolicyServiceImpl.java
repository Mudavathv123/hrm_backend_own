package com.hrms.hrm.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.WfhPolicy;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.WfhPolicyRepository;
import com.hrms.hrm.service.WfhPolicyService;

import lombok.RequiredArgsConstructor;


@Service
@Transactional
@RequiredArgsConstructor
public class WfhPolicyServiceImpl implements WfhPolicyService {

    private final WfhPolicyRepository wfhPolicyRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public void enableGlobalWFH() {
        wfhPolicyRepository.disableAll(); 
        WfhPolicy policy = new WfhPolicy();
        policy.setGlobal(true);
        policy.setEnabled(true);
        wfhPolicyRepository.save(policy);
    }

    @Override
    public void enableEmployeeWFH(UUID employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        WfhPolicy policy = new WfhPolicy();
        policy.setEmployee(employee);
        policy.setGlobal(false);
        policy.setEnabled(true);
        wfhPolicyRepository.save(policy);
    }

    @Override
<<<<<<< HEAD
    public void disableEmployeeWFH(UUID employeeId) {
        wfhPolicyRepository.disableByEmployeeId(employeeId);
    }

    @Override
    public boolean isWfhEnabledForEmployee(UUID employeeId) {
        return wfhPolicyRepository.existsByIsGlobalTrueAndEnabledTrue()
                || wfhPolicyRepository.existsByEmployee_IdAndEnabledTrue(employeeId);
    }

    @Override
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    public void disableAllWFH() {
        wfhPolicyRepository.disableAll();
    }
}
