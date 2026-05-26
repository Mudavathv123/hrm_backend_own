package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.dto.BirthdayDto;
import com.hrms.hrm.dto.EmployeeRequestDto;
import com.hrms.hrm.dto.EmployeeResponseDto;
import com.hrms.hrm.dto.ResignEmployeeRequestDto;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.service.EmployeeService;
import com.hrms.hrm.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final UserServiceImpl userServiceImpl;
    private final EmployeeService employeeService;
    private final AuditLogService auditLogService;

    @DeleteMapping("/{id}/avatar")
    public ResponseEntity<EmployeeResponseDto> deleteAvatar(@PathVariable UUID id) {
        return ResponseEntity.ok(employeeService.deleteAvatar(id.toString()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDto>>> getActiveEmployees() {
        List<EmployeeResponseDto> activeEmployees = employeeService.getActiveEmployees();
        return ResponseEntity.ok(
                ApiResponse.success(activeEmployees, "Active employees fetched successfully"));
    }

    @GetMapping("/inactive")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDto>>> getInactiveEmployees() {
        List<EmployeeResponseDto> inactiveEmployees = employeeService.getInactiveEmployees();
        return ResponseEntity.ok(
                ApiResponse.success(inactiveEmployees, "Inactive employees fetched successfully"));
    }

    @GetMapping("/get-all-employees")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDto>>> getAllEmployees() {
        return ResponseEntity
                .ok(ApiResponse.success(employeeService.getAllEmployees(), "All employees information fetched.."));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponseDto>> createEmployee(@RequestBody EmployeeRequestDto request) {
        EmployeeResponseDto saved = employeeService.createEmployee(request);
        auditLogService.log("CREATE", "EMPLOYEES", "Created employee: " + formatEmployeeAuditName(saved));
        return ResponseEntity
                .ok(ApiResponse.success(saved, "Employee added successfully.."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDto>> updateEmployee(@RequestBody EmployeeRequestDto request,
            @PathVariable("id") String id) {
        EmployeeResponseDto updated = employeeService.updateEmployee(request, UUID.fromString(id));
        auditLogService.log("UPDATE", "EMPLOYEES", "Updated employee: " + formatEmployeeAuditName(updated));
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDto>> getEmployeeById(@PathVariable("id") String id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeById(UUID.fromString(id)),
                "Employee information fetched successfully.."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMapping(@PathVariable String id) {
        EmployeeResponseDto employee = employeeService.getEmployeeById(UUID.fromString(id));
        employeeService.deleteEmployeeById(UUID.fromString(id));
        auditLogService.log("DELETE", "EMPLOYEES", "Deleted employee: " + formatEmployeeAuditName(employee));
        return ResponseEntity.ok(ApiResponse.success(null, "The employee deleted successfully..."));
    }

    @GetMapping("/department/{id}")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDto>>> getEmployeeByDepartments(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeByDepartments(id)));
    }

    @PostMapping(value = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<EmployeeResponseDto>> uploadAvatar(
            @PathVariable String id,
            @RequestParam("avatar") MultipartFile file) {
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.uploadAvatar(id, file),
                        "Avatar uploaded successfully"));
    }

    @PostMapping("/resign")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<String> resignEmployee(
            @RequestBody ResignEmployeeRequestDto request) {
        try {
            userServiceImpl.resignEmployee(
                    request.getEmployeeId(),
                    request.getLastWorkingDay() != null ? request.getLastWorkingDay() : request.getResignationDate(),
                    request.getReason());

            EmployeeResponseDto employee = employeeService.getEmployeeById(request.getEmployeeId());
            auditLogService.log("RESIGN", "EMPLOYEES", "Employee resigned: " + formatEmployeeAuditName(employee));
            return ResponseEntity.ok().build();
        }catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<Void> reactivate(@PathVariable("id") UUID id) {
        userServiceImpl.reactivateEmployee(id);
        EmployeeResponseDto employee = employeeService.getEmployeeById(id);
        auditLogService.log("REACTIVATE", "EMPLOYEES", "Reactivated employee: " + formatEmployeeAuditName(employee));
        return ResponseEntity.ok().build();
    }

    private String formatEmployeeAuditName(EmployeeResponseDto employee) {
        String name = (employee.getFirstName() + " " + employee.getLastName()).trim();
        return name + " (Code: " + employee.getEmployeeId() + ")";
    }

    @GetMapping("/birthdays")
    public ResponseEntity<List<EmployeeResponseDto>> getBirthdaysByMonth(
            @RequestParam(required = false) Integer month) {

        return ResponseEntity.ok(employeeService.getBirthdaysByMonth(month));
    }

    @GetMapping("/birthdays/count")
    public ResponseEntity<Long> getBirthdayCount(
            @RequestParam(required = false) Integer month) {

        return ResponseEntity.ok(employeeService.getBirthdayCountByMonth(month));
    }

    @GetMapping("/birthdays/monthly")
    public ResponseEntity<List<BirthdayDto>> getMonthlyBirthdays(
            @RequestParam(required = false) Integer month,
            @RequestParam(defaultValue = "false") boolean upcomingOnly) {

        return ResponseEntity.ok(
                employeeService.getMonthlyBirthdays(month, upcomingOnly));
    }
}
