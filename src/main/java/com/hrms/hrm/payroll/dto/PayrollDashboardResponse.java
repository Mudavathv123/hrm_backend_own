package com.hrms.hrm.payroll.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayrollDashboardResponse {
    private DashboardStats stats;
    private List<SalaryTrendDTO> trends;
    private List<PieChartDTO> salaryDistribution;
}
