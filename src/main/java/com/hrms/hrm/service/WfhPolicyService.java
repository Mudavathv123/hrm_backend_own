package com.hrms.hrm.service;

import java.util.UUID;

public interface WfhPolicyService {
    void enableGlobalWFH();
    void enableEmployeeWFH(UUID employeeId);
<<<<<<< HEAD
    void disableEmployeeWFH(UUID employeeId);
    boolean isWfhEnabledForEmployee(UUID employeeId);
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    void disableAllWFH();
}
