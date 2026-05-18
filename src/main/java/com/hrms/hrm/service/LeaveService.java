package com.hrms.hrm.service;

import com.hrms.hrm.dto.*;

import java.util.List;
import java.util.UUID;

public interface LeaveService {

    LeaveResponseDto applyLeave(LeaveRequestDto request);

    LeaveResponseDto actOnLeave(UUID leaveId, LeaveActionRequestDto actionRequest);

    LeaveResponseDto updateLeave(UUID leaveId, LeaveRequestDto request);

    List<LeaveResponseDto> getLeavesForEmployee(UUID employeeId);

    List<LeaveResponseDto> getPendingLeaves();

    List<LeaveResponseDto> getAllLeaves();

    LeaveBalanceDto getLeaveBalance(UUID employeeId);

    LeaveSummaryDto getLeaveSummary();

    void deleteLeave(UUID leaveId);

    LeaveResponseDto applyLeaveByHR(LeaveRequestDto request, UUID hrEmployeeId);
}
