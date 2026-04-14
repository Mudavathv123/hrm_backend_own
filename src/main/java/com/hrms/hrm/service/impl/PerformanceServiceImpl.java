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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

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

    @Override
    public List<PerformanceReview> getAllPerformanceReviews() {
        return repository.findAll();
    }

    @Override
    public List<PerformanceReview> getPerformanceReviewsByEmployeeId(UUID employeeId) {
        return repository.findByEmployeeId(employeeId);
    }

    @Override
    public PerformanceReview getPerformanceReviewById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Performance Review not found"));
    }

    @Override
    @Transactional
    public PerformanceReview createPerformanceReview(PerformanceReview review) {
        resolveEmployee(review);
        calculateDynamicScore(review);
        PerformanceReview saved = repository.save(review);
        auditLogService.log("CREATE", "PERFORMANCE", "Created performance review cycle for " + saved.getEmployeeName());
        return saved;
    }

    private void resolveEmployee(PerformanceReview review) {
        if (review.getEmployeeName() != null && review.getEmployeeId() == null) {
            List<Employee> allEmployees = employeeRepository.findAll();
            for (Employee e : allEmployees) {
                String fullName = e.getFirstName() + " " + e.getLastName();
                if (fullName.equalsIgnoreCase(review.getEmployeeName())) {
                    review.setEmployeeId(e.getId());
                    break;
                }
            }
        }
    }

    @Override
    @Transactional
    public PerformanceReview updatePerformanceReview(UUID id, PerformanceReview reviewDetails) {
        PerformanceReview existing = getPerformanceReviewById(id);
        existing.setEmployeeName(reviewDetails.getEmployeeName());
        existing.setReviewer(reviewDetails.getReviewer());
        existing.setReviewType(reviewDetails.getReviewType());
        existing.setCycle(reviewDetails.getCycle());
        existing.setStatus(reviewDetails.getStatus());
        existing.setDueDate(reviewDetails.getDueDate());
        existing.setNextReviewDate(reviewDetails.getNextReviewDate());
        existing.setManagerComments(reviewDetails.getManagerComments());
        existing.setStrengths(reviewDetails.getStrengths());
        existing.setFocusAreas(reviewDetails.getFocusAreas());
        
        // Recalculate based on recent data
        calculateDynamicScore(existing);
        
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
    
    private void calculateDynamicScore(PerformanceReview review) {
        if (review.getEmployeeName() == null) return;
        
        List<Employee> allEmployees = employeeRepository.findAll();
        Employee target = null;
        for (Employee e : allEmployees) {
            String fullName = e.getFirstName() + " " + e.getLastName();
            if (fullName.equalsIgnoreCase(review.getEmployeeName())) {
                target = e;
                break;
            }
        }
        
        if (target == null) {
            return; // Cannot find employee, fallback to manually provided values if possible
        }
        
        double score = 100.0;
        
        // 1. Attendance & Late Login Evaluation
//        List<Attendance> attendances = attendanceRepository.findByEmployeeId(target.getId());
        LocalDate joiningDate = target.getJoiningDate();

        List<Attendance> attendances = attendanceRepository
                .findByEmployeeIdAndDateAfter(target.getId(), joiningDate);
        LocalDate today = LocalDate.now();

        attendances = attendances.stream()
                .filter(a -> !a.getDate().isAfter(today))
                .toList();

        long lateCount = attendances.stream().filter(a -> Boolean.TRUE.equals(a.getLate()) || Boolean.TRUE.equals(a.getLateLogin())).count();
        long absentCount = attendances.stream().filter(a -> Attendance.AttendanceStatus.ABSENT.equals(a.getStatus())).count();
        
        score -= (lateCount * 2.5); // Dedect 2.5 points for late login
        score -= (absentCount * 5.0); // Deduct 5 points per undocumented absence
        
        // 4. Project/Early Checkout check
        // Check for early checkouts by examining checkOutTime on present days
        long earlyCheckoutCount = attendances.stream()
            .filter(a -> a.getCheckOutTime() != null && a.getCheckOutTime().atZone(java.time.ZoneId.systemDefault()).toLocalTime().isBefore(java.time.LocalTime.of(17, 0)))
            .count();
        score -= (earlyCheckoutCount * 2.0); // Deduct for early checkouts
        
        // 2. EOD Submission Evaluation
        List<EodReport> eods = eodReportRepository.findByEmployeeId(target.getEmployeeId(), org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "date"));
        long presentDays = attendances.stream().filter(a -> a.getStatus() != Attendance.AttendanceStatus.ABSENT).count();
        if (presentDays > 0 && eods.size() < presentDays * 0.8) {
            score -= 15.0; // Penalty if EOD submission rate is less than 80% of present days
        }
        
        // 3. Task Completion Rate
        List<Task> tasks = taskRepository.findByAssignedToId(target.getId(), org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "dueDate"));
        long completedTasks = tasks.stream().filter(t -> com.hrms.hrm.model.Task.TaskStatus.COMPLETED.equals(t.getStatus())).count();
        long totalTasks = tasks.size();
        
        if (totalTasks > 0) {
            double taskCompletionRate = (double) completedTasks / totalTasks;
            if (taskCompletionRate < 0.5) score -= 25.0;
            else if (taskCompletionRate < 0.8) score -= 10.0;
        }

        // Clamp final score
        score = Math.max(0.0, Math.min(100.0, score));

        if (attendances.isEmpty()) {
            review.setOverallScore(50.0);
            return;
        }
        
        review.setOverallScore(score);
        review.setGoalsTotal((int)totalTasks);
        review.setGoalsCompleted((int)completedTasks);
        
        // Dynamic Calibration Status
        if (score >= 90) review.setCalibrationStatus("Top Performer");
        else if (score >= 70) review.setCalibrationStatus("Meets Expectations");
        else review.setCalibrationStatus("Needs Improvement");
    }
}
