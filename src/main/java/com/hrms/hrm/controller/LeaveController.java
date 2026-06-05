package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
<<<<<<< HEAD
import com.hrms.hrm.dto.*;
=======
import com.hrms.hrm.dto.LeaveActionRequestDto;
import com.hrms.hrm.dto.LeaveRequestDto;
import com.hrms.hrm.dto.LeaveResponseDto;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveResponseDto>> applyLeave(@RequestBody LeaveRequestDto request) {
        return ResponseEntity.ok(
                ApiResponse.success(leaveService.applyLeave(request), "Leave applied successfully"));
    }

    @PostMapping("/{leaveId}/action")
    public ResponseEntity<ApiResponse<LeaveResponseDto>> actOnLeave(
            @PathVariable UUID leaveId,
            @RequestBody LeaveActionRequestDto request) {

        return ResponseEntity.ok(
                ApiResponse.success(leaveService.actOnLeave(leaveId, request), "Leave updated successfully"));
    }

<<<<<<< HEAD
    @PutMapping("/{leaveId}")
    public ResponseEntity<ApiResponse<LeaveResponseDto>> updateLeave(
            @PathVariable UUID leaveId,
            @RequestBody LeaveRequestDto request) {

        return ResponseEntity.ok(
                ApiResponse.success(leaveService.updateLeave(leaveId, request), "Leave edited successfully"));
    }

    @GetMapping("/approve/{leaveId}")
    public ResponseEntity<String> approveLeave(@PathVariable UUID leaveId) {

        LeaveActionRequestDto request = new LeaveActionRequestDto();
        request.setAction("APPROVE");

        // system actor
        request.setActorEmployeeId(UUID.fromString("5c509ea8-0f29-422a-8d08-c487ba0d0fbb"));

        leaveService.actOnLeave(leaveId, request);

        return ResponseEntity.ok("Leave Approved Successfully");
    }

    @GetMapping("/reject/{leaveId}")
    public ResponseEntity<String> rejectLeave(@PathVariable UUID leaveId) {

        LeaveActionRequestDto request = new LeaveActionRequestDto();
        request.setAction("REJECT");

        request.setActorEmployeeId(UUID.fromString("5c509ea8-0f29-422a-8d08-c487ba0d0fbb"));

        leaveService.actOnLeave(leaveId, request);

        return ResponseEntity.ok("Leave Rejected Successfully");
    }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<LeaveResponseDto>>> getLeavesForEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(
                ApiResponse.success(leaveService.getLeavesForEmployee(employeeId), "Employee leaves fetched successfully"));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<LeaveResponseDto>>> getPendingLeaves() {
        return ResponseEntity.ok(
                ApiResponse.success(leaveService.getPendingLeaves(), "Pending leaves fetched successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LeaveResponseDto>>> getAllLeaves() {
        return ResponseEntity.ok(
                ApiResponse.success(leaveService.getAllLeaves(), "All leaves fetched successfully"));
    }
<<<<<<< HEAD

    @GetMapping("/balance/{employeeId}")
    public ResponseEntity<ApiResponse<LeaveBalanceDto>> getLeaveBalance(
            @PathVariable UUID employeeId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        leaveService.getLeaveBalance(employeeId),
                        "Leave balance fetched"
                )
        );
    }


    @GetMapping("/leave-summary")
    public ResponseEntity<ApiResponse<LeaveSummaryDto>> getLeaveSummary() {

        LeaveSummaryDto summary = leaveService.getLeaveSummary();

        return ResponseEntity.ok(
                ApiResponse.success(summary)
        );
    }

    @DeleteMapping("/{leaveId}")
    public ResponseEntity<ApiResponse<String>> deleteLeave(@PathVariable UUID leaveId) {

        leaveService.deleteLeave(leaveId);

        return ResponseEntity.ok(
                ApiResponse.success("Leave deleted successfully")
        );
    }

    @PostMapping("/apply-by-hr")
    public LeaveResponseDto applyLeaveByHR(
            @RequestBody LeaveRequestDto request,
            @RequestParam UUID hrEmployeeId
    ) {
        return leaveService.applyLeaveByHR(request, hrEmployeeId);
    }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
