package com.hrms.hrm.service;

import java.util.UUID;

public interface WfhPolicyService {
    void enableGlobalWFH();
    void enableEmployeeWFH(UUID employeeId);
    void disableEmployeeWFH(UUID employeeId);
    boolean isWfhEnabledForEmployee(UUID employeeId);
    void disableAllWFH();
}
