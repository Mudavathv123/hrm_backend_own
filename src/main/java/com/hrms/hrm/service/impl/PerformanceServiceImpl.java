package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.PerformanceReview;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.Attendance;
import com.hrms.hrm.model.EodReport;
import com.hrms.hrm.model.Task;
import com.hrms.hrm.repository.PerformanceReviewRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.AttendanceRepository;
import com.hrms.hrm.repository.EodReportRepository;
import com.hrms.hrm.repository.TaskRepository;
import com.hrms.hrm.service.PerformanceService;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.model.EmployeePerformanceMetrics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.hrms.hrm.model.Project;
import com.hrms.hrm.repository.ProjectRepository;

@Service
public class PerformanceServiceImpl implements PerformanceService {

    @Autowired
    private PerformanceReviewRepository repository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private EodReportRepository eodReportRepository;
    
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private ProjectRepository projectRepository;

    @Override
    public List<PerformanceReview> getAllPerformanceReviews() {
        return repository.findAll().stream()
                .map(this::enrichAvatar)
                .toList();
    }

    @Override
    public List<PerformanceReview> getPerformanceReviewsByEmployeeId(UUID employeeId) {
        return repository.findByEmployeeId(employeeId).stream()
                .map(this::enrichAvatar)
                .toList();
    }

    @Override
    public PerformanceReview getPerformanceReviewById(UUID id) {
        return enrichAvatar(repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Performance Review not found")));
    }

    /** Fills employeeAvatar from the Employee table if not already set. */
    private PerformanceReview enrichAvatar(PerformanceReview review) {
        if (review.getEmployeeAvatar() == null && review.getEmployeeId() != null) {
            employeeRepository.findById(review.getEmployeeId()).ifPresent(emp -> {
                String avatar = emp.getAvatar();
                if (avatar == null || avatar.isBlank()) {
                    avatar = "https://d1ujpx8cjlbvx.cloudfront.net/defaults/avatar.png";
                }
                review.setEmployeeAvatar(avatar);
            });
        }
        return review;
    }

    @Override
    @Transactional
    public PerformanceReview createPerformanceReview(PerformanceReview review) {
        resolveEmployee(review);
        calculateDynamicScore(review, null);
        PerformanceReview saved = repository.save(review);
        auditLogService.log("CREATE", "PERFORMANCE", "Created performance review cycle for " + saved.getEmployeeName());
        return saved;
    }

    private void resolveEmployee(PerformanceReview review) {
        if (review.getEmployeeName() != null && review.getEmployeeId() == null && !review.getEmployeeName().isEmpty() && !review.getEmployeeName().equalsIgnoreCase("All employees")) {
            List<Employee> allEmployees = employeeRepository.findAll();
            for (Employee e : allEmployees) {
                String fullName = e.getFirstName() + " " + e.getLastName();
                if (fullName.equalsIgnoreCase(review.getEmployeeName())) {
                    review.setEmployeeId(e.getId());
                    review.setEmployeeAvatar(e.getAvatar());
                    break;
                }
            }
        }
    }

    @Override
    @Transactional
    public List<PerformanceReview> createBulkPerformanceReviews(PerformanceReview template) {
        List<PerformanceReview> result = new ArrayList<>();
        List<Employee> allEmployees = employeeRepository.findAll();
        for (Employee e : allEmployees) {
            String fullName = e.getFirstName() + " " + e.getLastName();
            PerformanceReview review = PerformanceReview.builder()
                .employeeId(e.getId())
                .employeeAvatar(e.getAvatar())
                .employeeName(fullName)
                .reviewer(template.getReviewer())
                .reviewType(template.getReviewType())
                .cycle(template.getCycle())
                .status(template.getStatus() == null ? "Draft" : template.getStatus())
                .dueDate(template.getDueDate())
                .nextReviewDate(template.getNextReviewDate())
                .managerComments(template.getManagerComments())
                .build();
            calculateDynamicScore(review, null);
            result.add(repository.save(review));
        }
        if (!result.isEmpty()) {
            auditLogService.log("CREATE", "PERFORMANCE", "Created bulk " + template.getReviewType() + " reviews for " + result.size() + " employees.");
        }
        return result;
    }

    @Override
    @Transactional
    public PerformanceReview updatePerformanceReview(UUID id, PerformanceReview reviewDetails) {
        PerformanceReview existing = getPerformanceReviewById(id);
        if (reviewDetails.getEmployeeName() != null) existing.setEmployeeName(reviewDetails.getEmployeeName());
        if (reviewDetails.getReviewer() != null) existing.setReviewer(reviewDetails.getReviewer());
        if (reviewDetails.getReviewType() != null) existing.setReviewType(reviewDetails.getReviewType());
        if (reviewDetails.getCycle() != null) existing.setCycle(reviewDetails.getCycle());
        if (reviewDetails.getStatus() != null) existing.setStatus(reviewDetails.getStatus());
        if (reviewDetails.getDueDate() != null) existing.setDueDate(reviewDetails.getDueDate());
        if (reviewDetails.getNextReviewDate() != null) existing.setNextReviewDate(reviewDetails.getNextReviewDate());
        if (reviewDetails.getManagerComments() != null) existing.setManagerComments(reviewDetails.getManagerComments());
        if (reviewDetails.getStrengths() != null) existing.setStrengths(reviewDetails.getStrengths());
        if (reviewDetails.getFocusAreas() != null) existing.setFocusAreas(reviewDetails.getFocusAreas());
        
        // Recalculate based on recent data
        calculateDynamicScore(existing, null);
        
        PerformanceReview saved = repository.save(existing);
        auditLogService.log("UPDATE", "PERFORMANCE", "Updated performance review for " + saved.getEmployeeName() + " (Score: " + saved.getOverallScore() + ")");
        return saved;
    }

    @Override
    @Transactional
    public void deletePerformanceReview(UUID id) {
        PerformanceReview review = getPerformanceReviewById(id);
        repository.deleteById(id);
        auditLogService.log("DELETE", "PERFORMANCE", "Deleted performance review for " + review.getEmployeeName());
    }

    @Override
    public void sendPerformanceReminder(UUID id) {
        // Mock sending reminder logic
        System.out.println("Reminder sent for Performance Review ID: " + id);
    }
    
    private void calculateDynamicScore(PerformanceReview review, String filterMonth) {
        if (review.getEmployeeId() == null && review.getEmployeeName() == null) return;
        
        Employee target = null;
        if (review.getEmployeeId() != null) {
            target = employeeRepository.findById(review.getEmployeeId()).orElse(null);
        } else {
            List<Employee> allEmployees = employeeRepository.findAll();
            for (Employee e : allEmployees) {
                String fullName = e.getFirstName() + " " + e.getLastName();
                if (fullName.equalsIgnoreCase(review.getEmployeeName())) {
                    target = e;
                    break;
                }
            }
        }
        
        if (target == null) {
            return;
        }
        
        review.setEmployeeId(target.getId());
        review.setEmployeeAvatar(target.getAvatar());
        
        // Check if Monthly Review
        boolean isMonthly = "Monthly Review".equalsIgnoreCase(review.getReviewType());
        LocalDate startFilter = target.getJoiningDate();
        LocalDate endFilter = LocalDate.now();
        
        if (isMonthly) {
            YearMonth currMonth;
            try {
                if (filterMonth != null && !filterMonth.trim().isEmpty()) {
                    currMonth = YearMonth.parse(filterMonth);
                } else {
                    currMonth = YearMonth.now();
                }
            } catch (Exception e) {
                currMonth = YearMonth.now();
            }
            startFilter = currMonth.atDay(1);
            endFilter = currMonth.atEndOfMonth();
        }
        
        final LocalDate startD = startFilter;
        final LocalDate endD = endFilter;

        // 1. Attendance & punctuality (Weight: 40%)
        double attPoints = 40.0;
        List<Attendance> attendances = attendanceRepository.findByEmployeeIdAndDateAfter(target.getId(), startFilter.minusDays(1));
        attendances = attendances.stream()
            .filter(a -> !a.getDate().isAfter(endD))
            .filter(a -> !a.getDate().isBefore(startD))
            .toList();

        long lateCount = attendances.stream().filter(a -> Boolean.TRUE.equals(a.getLate()) || Boolean.TRUE.equals(a.getLateLogin())).count();
        long absentCount = attendances.stream().filter(a -> Attendance.AttendanceStatus.ABSENT.equals(a.getStatus())).count();
        long earlyCheckoutCount = attendances.stream()
            .filter(a -> a.getCheckOutTime() != null && a.getCheckOutTime().atZone(java.time.ZoneId.systemDefault()).toLocalTime().isBefore(java.time.LocalTime.of(17, 0)))
            .count();

        attPoints -= (lateCount * 2.5);
        attPoints -= (absentCount * 5.0);
        attPoints -= (earlyCheckoutCount * 2.0);
        attPoints = Math.max(0, attPoints);
        
        review.setAttendanceScore((attPoints / 40.0) * 5.0);
        StringBuilder attRem = new StringBuilder("Attendance is steady. ");
        if (lateCount > 0) attRem.append(lateCount).append(" late logins (deductions applied). ");
        if (absentCount > 0) attRem.append(absentCount).append(" undocumented absences. ");
        if (earlyCheckoutCount > 0) attRem.append(earlyCheckoutCount).append(" early checkouts.");
        review.setAttendanceRemarks(attRem.toString().trim());

        // 2. Task Completion (Weight: 40%)
        double taskPoints = 0.0;
        List<Task> tasks = taskRepository.findByAssignedToId(target.getId(), org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "dueDate"));
        tasks = tasks.stream().filter(t -> t.getDueDate() != null && !t.getDueDate().isBefore(startD) && !t.getDueDate().isAfter(endD)).toList();
        
        long completedTasks = tasks.stream().filter(t -> com.hrms.hrm.model.Task.TaskStatus.COMPLETED.equals(t.getStatus())).count();
        long totalTasks = tasks.size();
        
        if (totalTasks > 0) {
            double rate = (double) completedTasks / totalTasks;
            taskPoints = rate * 40.0;
            review.setTasksRemarks(String.format("Completion rate: %.0f%% (%d/%d tasks).", rate * 100, completedTasks, totalTasks));
        } else {
            taskPoints = 40.0; // Default if no tasks assigned
            review.setTasksRemarks("No tasks assigned in this cycle.");
        }
        review.setTasksScore((taskPoints / 40.0) * 5.0);

        // 3. EOD Reporting Consistency (Weight: 20%)
        double eodPoints = 20.0;
        List<EodReport> eods = eodReportRepository.findByEmployeeId(target.getEmployeeId(), org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "date"));
        eods = eods.stream().filter(e -> e.getDate() != null && !e.getDate().isBefore(startD) && !e.getDate().isAfter(endD)).toList();
        long presentDays = attendances.stream().filter(a -> a.getStatus() != Attendance.AttendanceStatus.ABSENT).count();
        double submissionRate = presentDays > 0 ? (double) eods.size() / presentDays : 1.0;
        
        if (presentDays > 0 && submissionRate < 0.8) {
            eodPoints -= 15.0;
            review.setEodRemarks(String.format("Low EOD submission rate (%.0f%%). Consistency is key.", submissionRate * 100));
        } else {
            review.setEodRemarks(String.format("Reporting is consistent (%.0f%% submission rate).", submissionRate * 100));
        }
        review.setEodScore((eodPoints / 20.0) * 5.0);

        // 4. Project Participation (Weight: 20%)
        double projectPoints = 0.0;
        List<Project> employeeProjects = projectRepository.findByAssignedEmployeesId(target.getId());
        
        if (!employeeProjects.isEmpty()) {
            double avgProgress = employeeProjects.stream()
                .mapToDouble(p -> p.getProgress() != null ? p.getProgress() : 0.0)
                .average()
                .orElse(0.0);
            
            // Base 10 points for being assigned + 10 points for progress
            projectPoints = 10.0 + (avgProgress / 10.0);
            review.setProjectRemarks(String.format("Assigned to %d project(s). Average progress: %.0f%%.", employeeProjects.size(), avgProgress));
        } else {
            review.setProjectRemarks("No projects assigned in this cycle.");
        }
        review.setProjectScore((projectPoints / 20.0) * 5.0);

        // Final Clamping & Mapping (Weighted: 30/30/20/20)
        // Redefining previous scores to fit new weights if they were mapped to 5.0 already
        // But calculateDynamicScore for specific fields already does (points/weight)*5
        // Let's recalculate the points based on new weights
        
        double totalScore = (attPoints * 30.0/40.0) + (taskPoints * 30.0/40.0) + eodPoints + projectPoints;
        review.setOverallScore(Math.max(0.0, Math.min(100.0, totalScore)));
        review.setGoalsTotal((int)totalTasks);
        review.setGoalsCompleted((int)completedTasks);
        
        if (totalScore >= 90) review.setCalibrationStatus("Top Performer");
        else if (totalScore >= 70) review.setCalibrationStatus("Meets Expectations");
        else review.setCalibrationStatus("Needs Improvement");
    }

    @Override
    public List<EmployeePerformanceMetrics> getPerformanceMetrics(String month) {
        List<EmployeePerformanceMetrics> metricsList = new ArrayList<>();
        List<Employee> employees = employeeRepository.findAll();
        
        for (Employee emp : employees) {
            // For Overall
            PerformanceReview overallTemp = new PerformanceReview();
            overallTemp.setEmployeeId(emp.getId());
            overallTemp.setEmployeeName(emp.getFirstName() + " " + emp.getLastName());
            overallTemp.setReviewType("Overall Review");
            calculateDynamicScore(overallTemp, null);
            
            // For Monthly
            PerformanceReview monthlyTemp = new PerformanceReview();
            monthlyTemp.setEmployeeId(emp.getId());
            monthlyTemp.setEmployeeName(emp.getFirstName() + " " + emp.getLastName());
            monthlyTemp.setReviewType("Monthly Review"); 
            monthlyTemp.setCycle("Monthly");
            calculateDynamicScore(monthlyTemp, month);
            
            EmployeePerformanceMetrics metrics = EmployeePerformanceMetrics.builder()
                .employeeId(emp.getId())
                .employeeName(emp.getFirstName() + " " + emp.getLastName())
                .employeeAvatar(emp.getAvatar())
                .department(emp.getDepartment() != null ? emp.getDepartment().getName() : "N/A")
                .title(emp.getDesignation() != null ? emp.getDesignation() : "N/A")
                
                .overallScore(overallTemp.getOverallScore())
                .overallAttendanceScore(overallTemp.getAttendanceScore())
                .overallTaskScore(overallTemp.getTasksScore())
                .overallEodScore(overallTemp.getEodScore())
                .overallProjectScore(overallTemp.getProjectScore())
                .overallRemarks("Att: " + overallTemp.getAttendanceRemarks() + " | Tasks: " + overallTemp.getTasksRemarks() + " | Proj: " + overallTemp.getProjectRemarks())
                
                .currentMonthScore(monthlyTemp.getOverallScore())
                .currentMonthAttendanceScore(monthlyTemp.getAttendanceScore())
                .currentMonthTaskScore(monthlyTemp.getTasksScore())
                .currentMonthEodScore(monthlyTemp.getEodScore())
                .currentMonthProjectScore(monthlyTemp.getProjectScore())
                .currentMonthRemarks("Att: " + monthlyTemp.getAttendanceRemarks() + " | Tasks: " + monthlyTemp.getTasksRemarks())
                
                .goalsCompleted(overallTemp.getGoalsCompleted())
                .goalsTotal(overallTemp.getGoalsTotal())
                .build();
                
            metricsList.add(metrics);
        }
        return metricsList;
    }
}
