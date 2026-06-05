package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.AdminPasswordChangeDto;
import com.hrms.hrm.dto.ChangePasswordRequestDto;
import com.hrms.hrm.dto.UpdateProfileRequestDto;
import com.hrms.hrm.dto.UpdateProfileResponseDto;
import com.hrms.hrm.error.InactiveUserException;
import com.hrms.hrm.error.ResourceNotFoundException;
<<<<<<< HEAD

import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
import com.hrms.hrm.payroll.config.ExperienceLetterPdfGenerator;
import com.hrms.hrm.payroll.config.RelievingLetterPdfGenerator;
import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.payroll.service.impl.DocumentService;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.service.UserService;

import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
=======
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

<<<<<<< HEAD
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mock.web.MockMultipartFile;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
<<<<<<< HEAD
@Slf4j
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeRepository employeeRepository;
<<<<<<< HEAD
    private final ExperienceLetterPdfGenerator experienceGenerator;
    private final RelievingLetterPdfGenerator relievingGenerator;
    private final JavaMailSender mailSender;
    private final FileStorageService fileStorageService;
    private  final DocumentService documentService;
    private final DocumentRepository documentRepository;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    @Override
    public UpdateProfileResponseDto updateProfile(UpdateProfileRequestDto request) {

        User user = getCurrentUser();

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new InactiveUserException("Inactive user cannot update profile");
        }

        user.setUsername(request.getName());
        user.setEmail(request.getEmail());

        user = userRepository.save(user);
        return UpdateProfileResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getUsername())
                .build();
    }

    @Override
    public void changePassword(ChangePasswordRequestDto request) {
        User user = getCurrentUser();

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new InactiveUserException("Inactive user cannot change password");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private User getCurrentUser() {

        return userRepository.findById(getLoggedUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id : " + getLoggedUserId()));
    }

    private Long getLoggedUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username : " + username))
                .getId();
    }

<<<<<<< HEAD

    @Transactional
    public void resignEmployee(UUID employeeId, LocalDate lastWorkingDay, String reason) throws Exception {
=======
    @Transactional
    public void resignEmployee(UUID employeeId, LocalDate resignationDate, String reason) {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

<<<<<<< HEAD
        if (lastWorkingDay == null) {
            lastWorkingDay = LocalDate.now();
        }

        employee.setIsActive(false);
        employee.setResignationDate(lastWorkingDay);
=======
        employee.setIsActive(false);
        employee.setResignationDate(resignationDate);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        employee.setResignationReason(reason);

        User user = userRepository.findByEmployee(employee)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setIsActive(false);
        user.setLockedUntil(LocalDateTime.now().plusYears(100));

        employeeRepository.save(employee);
        userRepository.save(user);
<<<<<<< HEAD

        // Generate + Upload (returns S3 key)
        String expKey = experienceGenerator.generateExperienceLetter(employeeId);
        String relKey = relievingGenerator.generateRelievingLetter(employeeId);

        // Save DB
        saveGeneratedDocument(employeeId, expKey, "EXPERIENCE_LETTER");
        saveGeneratedDocument(employeeId, relKey, "RELIEVING_LETTER");

        try {
            sendEmail(employee, expKey, relKey);
        } catch (Exception emailError) {
            log.warn("Exit documents generated, but email delivery failed for employee {}: {}",
                    employee.getEmployeeId(), emailError.getMessage());
        }
    }



    public void saveGeneratedDocument(UUID empId, String s3Key, String type) {
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Document doc = new Document();
        doc.setEmployeeId(empId);
        doc.setDocumentType(type);
        doc.setDocumnetType(type);
        doc.setContentType("application/pdf");
        doc.setS3Url(s3Key);
        doc.setFileName(generatedLetterFileName(type, employee.getEmployeeId()));
        doc.setUploadedAt(LocalDateTime.now());
        doc.setDownloadCount(0);

        documentRepository.save(doc);
    }

    private String generatedLetterFileName(String type, String employeeCode) {
        if ("RELIEVING_LETTER".equals(type)) {
            return "Relieving_Letter_" + employeeCode + ".pdf";
        }
        return "Experience_Letter_" + employeeCode + ".pdf";
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    @Transactional
    public void reactivateEmployee(UUID employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        employee.setIsActive(true);
        employee.setResignationDate(null);
        employee.setResignationReason(null);

        User user = userRepository.findByEmployee(employee)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setIsActive(true);
        user.setLockedUntil(null);
        user.setFailedLoginAttempts(0);

        employeeRepository.save(employee);
        userRepository.save(user);
    }

    @Override
@Transactional
public void changeAdminPassword(AdminPasswordChangeDto request) {

    Authentication authentication = 
        SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> 
                new ResourceNotFoundException("User not found"));

    if (user.getRole() != User.Role.ROLE_ADMIN) {
        throw new AccessDeniedException("Only admin can change admin password");
    }

    
    if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
        throw new BadCredentialsException("Old password is incorrect");
    }

    
    user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    userRepository.save(user);
}

<<<<<<< HEAD
    @Override
    public void saveFcmToken(String token) {

        // Get logged-in user email from SecurityContext
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFcmToken(token);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void removeFcmToken() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFcmToken(null);
        userRepository.save(user);
    }


    private void sendEmail(Employee emp, String expKey, String relKey) throws Exception {

        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true);

        helper.setTo(emp.getEmail());
        helper.setSubject("Exit Documents");

        helper.setText("Dear " + emp.getFirstName() + ",\n\nAttached documents.");

        // Convert InputStream → byte[]
        byte[] expBytes = fileStorageService.downloadFile(expKey).readAllBytes();
        byte[] relBytes = fileStorageService.downloadFile(relKey).readAllBytes();

        helper.addAttachment("Experience.pdf", new ByteArrayResource(expBytes));
        helper.addAttachment("Relieving.pdf", new ByteArrayResource(relBytes));

        mailSender.send(msg);
    }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

}
