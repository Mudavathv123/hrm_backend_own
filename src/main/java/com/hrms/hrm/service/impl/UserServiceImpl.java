package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.AdminPasswordChangeDto;
import com.hrms.hrm.dto.ChangePasswordRequestDto;
import com.hrms.hrm.dto.UpdateProfileRequestDto;
import com.hrms.hrm.dto.UpdateProfileResponseDto;
import com.hrms.hrm.error.InactiveUserException;
import com.hrms.hrm.error.ResourceNotFoundException;

import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
import com.hrms.hrm.payroll.config.ExperienceLetterPdfGenerator;
import com.hrms.hrm.payroll.config.RelievingLetterPdfGenerator;
import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.service.UserService;

import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeRepository employeeRepository;
    private final ExperienceLetterPdfGenerator experienceGenerator;
    private final RelievingLetterPdfGenerator relievingGenerator;
    private final JavaMailSender mailSender;
    private final FileStorageService fileStorageService;
    private final DocumentRepository documentRepository;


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


    @Transactional
    public void resignEmployee(UUID employeeId, LocalDate lastWorkingDay, String reason) throws Exception {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (lastWorkingDay == null) {
            lastWorkingDay = LocalDate.now();
        }

        employee.setIsActive(false);
        employee.setResignationDate(lastWorkingDay);
        employee.setResignationReason(reason);

        User user = userRepository.findByEmployee(employee)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setIsActive(false);
        user.setLockedUntil(LocalDateTime.now().plusYears(100));

        employeeRepository.save(employee);
        userRepository.save(user);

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
        helper.setSubject("Exit Documents - " + employeeFullName(emp) + " (" + emp.getEmployeeId() + ")");
        helper.setText(buildExitDocumentEmail(emp), true);
        helper.addInline("companyLogo", new ClassPathResource("static/logo/company-logo.png"));

        byte[] expBytes = fileStorageService.downloadFile(expKey).readAllBytes();
        byte[] relBytes = fileStorageService.downloadFile(relKey).readAllBytes();

        helper.addAttachment(generatedLetterFileName("EXPERIENCE_LETTER", emp.getEmployeeId()), new ByteArrayResource(expBytes));
        helper.addAttachment(generatedLetterFileName("RELIEVING_LETTER", emp.getEmployeeId()), new ByteArrayResource(relBytes));

        mailSender.send(msg);
    }

    private String buildExitDocumentEmail(Employee emp) {
        String employeeName = htmlEscape(employeeFullName(emp));
        String employeeCode = htmlEscape(emp.getEmployeeId());
        String lastWorkingDay = emp.getResignationDate() != null
                ? emp.getResignationDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                : "N/A";

        return """
                <p>Dear <b>%s</b>,</p>

                <p>Greetings from Raynx Systems Private Limited.</p>

                <p>This is to confirm that your exit formalities have been completed in our HRMS records.</p>

                <p>
                    <b>Employee Name:</b> %s<br>
                    <b>Employee ID:</b> %s<br>
                    <b>Last Working Day:</b> %s
                </p>

                <p>Please find attached the following official exit documents for your records:</p>
                <ol>
                    <li>Experience Letter</li>
                    <li>Relieving Letter</li>
                </ol>

                <p>The attached PDF documents are password protected. Please use the password format:
                <b>firstname in lowercase + date of birth in DDMMYYYY format</b>.</p>

                <p>We appreciate your contributions during your tenure with Raynx Systems Private Limited and wish you continued success in your future endeavors.</p>

                <p>Best Regards,<br>
                <b>HR Team</b><br>
                Raynx Systems Private Limited</p>

                <p style="margin-top:24px;">
                    <img src="cid:companyLogo" alt="Raynx Systems Private Limited" style="width:140px;height:auto;">
                </p>
                """.formatted(employeeName, employeeName, employeeCode, lastWorkingDay);
    }

    private String employeeFullName(Employee emp) {
        return ((emp.getFirstName() == null ? "" : emp.getFirstName()) + " "
                + (emp.getLastName() == null ? "" : emp.getLastName())).trim();
    }

    private String htmlEscape(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

}
