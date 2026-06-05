package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.DepartmentRequestDto;
import com.hrms.hrm.dto.DepartmentResponseDto;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Department;
import com.hrms.hrm.repository.DepartmentRepository;
import com.hrms.hrm.service.DepartmentService;
<<<<<<< HEAD
import com.hrms.hrm.service.AuditLogService;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
<<<<<<< HEAD
    private final AuditLogService auditLogService;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @Override
    public List<DepartmentResponseDto> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(DtoMapper::toDto).toList();
    }

    @Override
    public DepartmentResponseDto createDepartment(DepartmentRequestDto request) {
        Department department = departmentRepository.save(DtoMapper.toEntity(request));
<<<<<<< HEAD
        auditLogService.log("CREATE", "SYSTEM", "Created department: " + department.getName());
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        return DtoMapper.toDto(department);
    }

    @Override
    public DepartmentResponseDto updateDepartment(DepartmentRequestDto request, UUID uuid) {
        Department department = departmentRepository.findById(uuid).orElseThrow(() -> new ResourceNotFoundException("Department not found with id : "+uuid));

        if(request.getName() != null)
            department.setName(request.getName());
        department = departmentRepository.save(department);
<<<<<<< HEAD
        auditLogService.log("UPDATE", "SYSTEM", "Updated department name to: " + department.getName());
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        return DtoMapper.toDto(department);
    }

    @Override
    public Void deleteDepartmentById(UUID uuid) {
<<<<<<< HEAD
        Department dept = departmentRepository.findById(uuid).orElseThrow(() -> new ResourceNotFoundException("Department not found with id : " +uuid));
        departmentRepository.deleteById(uuid);
        auditLogService.log("DELETE", "SYSTEM", "Deleted department: " + dept.getName());
=======
        departmentRepository.findById(uuid).orElseThrow(() -> new ResourceNotFoundException("Department not found with id : " +uuid));
        departmentRepository.deleteById(uuid);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        return null;
    }
}
