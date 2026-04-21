package com.hrms.hrm.payroll.controller;


import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/verify")
@RequiredArgsConstructor
public class VerificationController {

    private final EmployeeRepository repo;

    @GetMapping("/{id}")
    public ResponseEntity<?> verify(@PathVariable UUID id) {

        Employee emp = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found"));

        return ResponseEntity.ok(Map.of(
                "name", emp.getFirstName() + " " + emp.getLastName(),
                "designation", emp.getDesignation(),
                "status", emp.getIsActive() ? "Active" : "Relieved"
        ));
    }
}
