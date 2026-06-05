package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.BirthdayDto;
import com.hrms.hrm.dto.EmployeeRequestDto;
import com.hrms.hrm.dto.EmployeeResponseDto;
import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.error.EmployeeAlreadyExistException;
import com.hrms.hrm.error.FileUploadException;
import com.hrms.hrm.error.InactiveEmployeeException;
import com.hrms.hrm.error.ResourceNotFoundException;

import com.hrms.hrm.model.Department;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.DepartmentRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.EmployeeService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired(required = false)
    private S3Client s3Client;

    @Value("${aws.use-s3:}")
    private boolean useS3;

    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;


    @Value("${aws.s3.bucket:}")
    private String bucketName;

    @Value("${aws.cloudfront.domain:}")
    private String cloudFrontDomain;

    @Override
    public List<EmployeeResponseDto> getAllEmployees() {


        return employeeRepository.findAllByIsActiveTrue().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    public EmployeeResponseDto createEmployee(EmployeeRequestDto request) {
        Employee existingEmployee = employeeRepository.findByEmail(request.getEmail());

        Department department = departmentRepository.findDepartmentByName(request.getDepartmentName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with name: " + request.getDepartmentName()));

        if (existingEmployee != null) {
            throw new EmployeeAlreadyExistException("Employee already exists with email: " + request.getEmail());
        }

        Employee employee = DtoMapper.toEntity(request);
        employee.setDepartment(department);
        employee.setIsActive(true);
        employee.setResignationDate(null);

        // Check duplicate employeeId
        if (employeeRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new EmployeeAlreadyExistException(
                    "Employee ID already exists: " + request.getEmployeeId());
        }

        employee = employeeRepository.save(employee);

        User.Role role = User.Role.ROLE_EMPLOYEE;

        if (request.getRole() != null)
            role = User.Role.valueOf("ROLE_" + request.getRole().toUpperCase());

        User user = User.builder()
                .role(role)
                .username(request.getFirstName() + " " + request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .createdAt(LocalDateTime.now())
                .isActive(true)
                .employee(employee)
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);


        try {
            notificationService.sendNotification(
                    NotificationRequestDto.builder()
                            .type("INFO")
                            .date(LocalDate.now())
                            .title("New Employee Added")
                            .message("Employee " + employee.getFirstName() + " " + employee.getLastName()
                                    + " has been added to department " + department.getName())
                            .senderId(null)
                            .receiverId(null)
                            .targetRole("ROLE_ADMIN")
                            .clickAction("/employees")
                            .build());
            log.info("Notification sent for new employee: {}", employee.getEmail());
        } catch (Exception e) {
            log.error("Failed to send notification for new employee {}: {}", employee.getEmail(), e.getMessage(), e);
        }

        auditLogService.log("CREATE", "EMPLOYEES", "Added new employee: " + employee.getFirstName() + " " + employee.getLastName() + " (Code: " + employee.getEmployeeId() + ")");

        return DtoMapper.toDto(employee);
    }

    @Override
    public EmployeeResponseDto updateEmployee(EmployeeRequestDto request, UUID id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        User user = userRepository.findByEmployee(employee)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for employee id: " + id));

        if (!employee.getIsActive()) {
            throw new InactiveEmployeeException("Cannot update inactive employee");
        }
        Department department = null;
        if (request.getDepartmentName() != null) {
            department = departmentRepository.findDepartmentByName(request.getDepartmentName())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department not found with name: " + request.getDepartmentName()));
        }

        if (request.getEmployeeId() != null)
            employee.setEmployeeId(request.getEmployeeId());
        if (request.getFirstName() != null)
            employee.setFirstName(request.getFirstName());
        if (request.getLastName() != null)
            employee.setLastName(request.getLastName());
        if (request.getEmail() != null)
            employee.setEmail(request.getEmail());
        if (request.getPhone() != null)
            employee.setPhone(request.getPhone());
        if (request.getDesignation() != null)
            employee.setDesignation(request.getDesignation());
        if (request.getGender() != null)
            employee.setGender(request.getGender());
        if (request.getJoiningDate() != null)
            employee.setJoiningDate(request.getJoiningDate());
        if (request.getDateOfBirth() != null)
            employee.setDateOfBirth(request.getDateOfBirth());
        if (request.getAddress() != null)
            employee.setAddress(request.getAddress());
        if (request.getDepartmentName() != null)
            employee.setDepartment(department);
        if (request.getRole() != null && !request.getRole().isBlank()) {
            try {
                User.Role role = User.Role.valueOf("ROLE_" + request.getRole().toUpperCase());
                user.setRole(role);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid role provided: " + request.getRole());
            }
        }

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        if (request.getFirstName() != null || request.getLastName() != null) {
            user.setUsername(
                    (request.getFirstName() != null ? request.getFirstName() : employee.getFirstName())
                            + " "
                            + (request.getLastName() != null ? request.getLastName() : employee.getLastName()));
        }

        userRepository.save(user);

        employee = employeeRepository.save(employee);

        try {
            notificationService.sendNotification(
                    NotificationRequestDto.builder()
                            .type("INFO")
                            .date(LocalDate.now())
                            .title("Employee Updated")
                            .message("Employee " + employee.getFirstName() + " " + employee.getLastName()
                                    + " has been updated.")
                            .senderId(null)
                            .receiverId(null)
                            .targetRole("ROLE_ADMIN")
                            .clickAction("/employees")
                            .build());
            log.info("Notification sent for updated employee: {}", employee.getEmail());
        } catch (Exception e) {
            log.error("Failed to send notification for updated employee {}: {}", employee.getEmail(), e.getMessage(),
                    e);
        }

        auditLogService.log("UPDATE", "EMPLOYEES", "Updated employee details for: " + employee.getFirstName() + " " + employee.getLastName() + " (Code: " + employee.getEmployeeId() + ")");

        return DtoMapper.toDto(employee);
    }

    @Override
    public EmployeeResponseDto getEmployeeById(UUID id) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        return DtoMapper.toDto(emp);
    }

    @Override
    public Void deleteEmployeeById(UUID id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        employee.setIsActive(false);
        employee.setResignationDate(LocalDate.now());
        employeeRepository.save(employee);

        User user = userRepository.findByEmployee(employee).orElse(null);
        if (user != null) {
            user.setIsActive(false);
            user.setLockedUntil(null);
            userRepository.save(user);
        }

        try {
            notificationService.sendNotification(
                    NotificationRequestDto.builder()
                            .type("ALERT")
                            .date(LocalDate.now())
                            .title("Employee Deactivated")
                            .message("Employee " + employee.getFirstName() + " " + employee.getLastName()
                                    + " has been marked inactive.")
                            .senderId(null)
                            .receiverId(null)
                            .targetRole("ROLE_ADMIN")
                            .clickAction("/employees")
                            .build());
        } catch (Exception e) {
            log.error("Notification failed for employee deactivation {}", employee.getEmail(), e);
        }

        auditLogService.log("DELETE", "EMPLOYEES", "Deactivated employee: " + employee.getFirstName() + " " + employee.getLastName() + " (Code: " + employee.getEmployeeId() + ")");

        return null;
    }

    @Override
    public List<EmployeeResponseDto> getEmployeeByDepartments(String id) {

        Department department = departmentRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id :" + id));

        return employeeRepository.findByDepartment(department)
                .stream()
                .filter(Employee::getIsActive)
                .map(DtoMapper::toDto)
                .toList();

    }

    @Override
    public EmployeeResponseDto uploadAvatar(String employeeId, MultipartFile file) {

        Employee employee = employeeRepository.findById(UUID.fromString(employeeId))
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + employeeId));

        if (!employee.getIsActive()) {
            throw new InactiveEmployeeException("Inactive employee cannot update avatar");
        }

        validateImage(file);

        String oldKey = null;
        if (employee.getAvatar() != null && !employee.getAvatar().isBlank()) {
            oldKey = employee.getAvatar()
                    .replace(cloudFrontDomain + "/", "");
        }

        try {

            String extension = getExtension(file.getOriginalFilename());

            String key = "avatars/" + employeeId + "/" +
                    UUID.randomUUID() + "-" + System.currentTimeMillis() + extension;

            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new FileUploadException("Invalid image file");
            }

            BufferedImage resizedImage = new BufferedImage(400, 400, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resizedImage.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(originalImage, 0, 0, 400, 400, null);
            g.dispose();

            ByteArrayOutputStream os = new ByteArrayOutputStream();
            ImageIO.write(resizedImage, "jpg", os);

            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType("image/jpeg")
                    .cacheControl("public, max-age=31536000, immutable")
                    .build();

            if (useS3 && s3Client != null) {
                s3Client.putObject(
                        putRequest,
                        RequestBody.fromBytes(os.toByteArray())
                );
            } else {
                throw new FileUploadException("S3 is disabled");
            }

            String avatarUrl = cloudFrontDomain + "/" + key;

            employee.setAvatar(avatarUrl);
            employeeRepository.save(employee);

            if (oldKey != null && !oldKey.isBlank()) {

                final String keyToDelete = oldKey;

                s3Client.deleteObject(builder -> builder.bucket(bucketName)
                        .key(keyToDelete)
                        .build());
            }

            log.info("Avatar uploaded successfully for employee {}", employee.getEmail());

            return DtoMapper.toDto(employee);

        } catch (Exception e) {
            log.error("Avatar upload failed for employee {}", employee.getEmail(), e);
            throw new FileUploadException("Failed to upload avatar", e);
        }
    }

    @Override
    public EmployeeResponseDto deleteAvatar(String employeeId) {
        Employee employee = employeeRepository.findById(UUID.fromString(employeeId))
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + employeeId));

        if (!employee.getIsActive()) {
            throw new InactiveEmployeeException("Inactive employee cannot delete avatar");
        }

        String oldKey = null;
        if (employee.getAvatar() != null && !employee.getAvatar().isBlank()) {
            oldKey = employee.getAvatar()
                    .replace(cloudFrontDomain + "/", "");
        }

        employee.setAvatar(null);
        employeeRepository.save(employee);

        if (oldKey != null && !oldKey.isBlank()) {
            final String keyToDelete = oldKey;
            s3Client.deleteObject(builder -> builder.bucket(bucketName)
                    .key(keyToDelete)
                    .build());
        }

        log.info("Avatar deleted successfully for employee {}", employee.getEmail());

        return DtoMapper.toDto(employee);
    }

    @Override
    public List<EmployeeResponseDto> getActiveEmployees() {
        return employeeRepository.findAllByIsActiveTrue()
                .stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    public List<EmployeeResponseDto> getInactiveEmployees() {

        List<Employee> inactiveEmployees = employeeRepository.findAllByIsActiveFalse();

        return inactiveEmployees.stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    public List<EmployeeResponseDto> getBirthdaysByMonth(Integer month) {

        int targetMonth = (month != null)
                ? month
                : LocalDate.now().getMonthValue();

        if (targetMonth < 1 || targetMonth > 12) {
            throw new IllegalArgumentException("Invalid month value");
        }

        return employeeRepository.findBirthdaysByMonth(targetMonth)
                .stream()
                .filter(emp -> emp.getDateOfBirth() != null)
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    public Long getBirthdayCountByMonth(Integer month) {

        int targetMonth = (month != null)
                ? month
                : LocalDate.now().getMonthValue();

        if (targetMonth < 1 || targetMonth > 12) {
            throw new IllegalArgumentException("Invalid month value");
        }

        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();

        if (targetMonth < currentMonth) {
            return 0L;
        }

        return employeeRepository.countBirthdaysByMonth(targetMonth);
    }

    @Override
    public List<BirthdayDto> getMonthlyBirthdays(Integer month, boolean upcomingOnly) {

        int targetMonth = (month != null)
                ? month
                : LocalDate.now().getMonthValue();

        if (targetMonth < 1 || targetMonth > 12) {
            throw new IllegalArgumentException("Invalid month value");
        }

        LocalDate today = LocalDate.now();

        return employeeRepository.findAllByIsActiveTrue()
                .stream()
                .filter(e -> e.getDateOfBirth() != null)
                .filter(e -> e.getDateOfBirth().getMonthValue() == targetMonth)
                .<BirthdayDto>map(emp -> {

                    LocalDate birthdayThisYear = emp.getDateOfBirth().withYear(today.getYear());

                    int daysRemaining = (int) ChronoUnit.DAYS.between(today, birthdayThisYear);

                    boolean isToday = daysRemaining == 0;

                    return BirthdayDto.builder()
                            .employeeId(emp.getId())
                            .firstName(emp.getFirstName())
                            .lastName(emp.getLastName())
                            .employeeCode(emp.getEmployeeId())
                            .dateOfBirth(emp.getDateOfBirth().toString())
                            .todayBirthday(isToday)
                            .daysRemaining(daysRemaining)
                            .build();
                })
                .filter(dto -> !upcomingOnly || dto.getDaysRemaining() >= 0)
                .sorted(Comparator.comparing(dto -> {
                    String dateStr = dto.getDateOfBirth();
                    return Integer.parseInt(dateStr.substring(8));
                }))
                .toList();
    }

    private void validateImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new FileUploadException("Uploaded file is empty");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new FileUploadException("File size exceeds 5MB limit");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                (!contentType.equals("image/jpeg")
                        && !contentType.equals("image/png")
                        && !contentType.equals("image/jpg")
                        && !contentType.equals("image/webp"))) {
            throw new FileUploadException("Invalid image type");
        }
    }

    private String getExtension(String filename) {

        if (filename == null || !filename.contains(".")) {
            return ".jpg";
        }

        return filename.substring(filename.lastIndexOf("."));
    }
}
