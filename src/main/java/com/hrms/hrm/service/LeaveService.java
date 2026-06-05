package com.hrms.hrm.service;

<<<<<<< HEAD
import com.hrms.hrm.dto.*;
=======
import com.hrms.hrm.dto.LeaveActionRequestDto;
import com.hrms.hrm.dto.LeaveRequestDto;
import com.hrms.hrm.dto.LeaveResponseDto;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import java.util.List;
import java.util.UUID;

public interface LeaveService {

    LeaveResponseDto applyLeave(LeaveRequestDto request);

    LeaveResponseDto actOnLeave(UUID leaveId, LeaveActionRequestDto actionRequest);

<<<<<<< HEAD
    LeaveResponseDto updateLeave(UUID leaveId, LeaveRequestDto request);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    List<LeaveResponseDto> getLeavesForEmployee(UUID employeeId);

    List<LeaveResponseDto> getPendingLeaves();

    List<LeaveResponseDto> getAllLeaves();
<<<<<<< HEAD

    LeaveBalanceDto getLeaveBalance(UUID employeeId);

    LeaveSummaryDto getLeaveSummary();

    void deleteLeave(UUID leaveId);

    LeaveResponseDto applyLeaveByHR(LeaveRequestDto request, UUID hrEmployeeId);
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
