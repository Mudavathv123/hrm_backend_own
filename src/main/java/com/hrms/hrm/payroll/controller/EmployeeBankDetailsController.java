package com.hrms.hrm.payroll.controller;

import java.util.UUID;

import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.error.UserNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.payroll.model.EmployeeBankDetails;
import com.hrms.hrm.payroll.repository.EmployeeBankDetailsRepository;
import com.hrms.hrm.payroll.service.EmployeeBankDetailsService;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.model.User;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bank-details")
@RequiredArgsConstructor
public class EmployeeBankDetailsController {

    private final EmployeeBankDetailsService bankService;
    private final EmployeeBankDetailsRepository bankRepo;
    private final UserRepository userRepository;

    @PostMapping("/{employeeId}")
    public EmployeeBankDetails addBankDetails(
            @PathVariable UUID employeeId,
            @RequestBody EmployeeBankDetails request) {

        return bankService.addBankDetails(employeeId, request);
    }

    // Employee views bank details
    @GetMapping("/{employeeId}")
    public EmployeeBankDetails getBankDetails(
            @PathVariable UUID employeeId) {

        return bankService.getBankDetails(employeeId);
    }

    @PutMapping("/{employeeId}")
    public EmployeeBankDetails updateBankDetails(
            @PathVariable UUID employeeId,
            @RequestBody EmployeeBankDetails request) {

        return bankService.updateBankDetails(employeeId, request);
    }

//
//    @PostMapping("/request-update")
//    public EmployeeBankDetails requestUpdate(
//            @RequestBody EmployeeBankDetails request,
//            Authentication authentication) {
//
//        // User user = userService.getLoggedInUser();
//
//        request.setApprovalStatus("PENDING");
//
//        return bankRepo.save(request);
//    }
//
//    @PutMapping("/{id}/approve")
//    public EmployeeBankDetails approveBankDetails(@PathVariable Long id) {
//
//        EmployeeBankDetails bank = bankRepo.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Not found"));
//
//        bank.setApprovalStatus("APPROVED");
//
//        return bankRepo.save(bank);
//    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}