package com.hrms.hrm.service;

import com.hrms.hrm.model.EmployeePerformanceMetrics;
import com.hrms.hrm.model.PerformanceReview;

import java.util.List;
import java.util.UUID;

public interface PerformanceService {
    List<PerformanceReview> getAllPerformanceReviews();
    List<PerformanceReview> getPerformanceReviewsByEmployeeId(UUID employeeId);
    PerformanceReview getPerformanceReviewById(UUID id);
    PerformanceReview createPerformanceReview(PerformanceReview review);
    List<PerformanceReview> createBulkPerformanceReviews(PerformanceReview template);
    PerformanceReview updatePerformanceReview(UUID id, PerformanceReview review);
    List<EmployeePerformanceMetrics> getPerformanceMetrics(String month);
    void deletePerformanceReview(UUID id);
    void sendPerformanceReminder(UUID id);
}
