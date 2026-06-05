package com.hrms.hrm.payroll.service;

<<<<<<< HEAD
import java.util.List;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import java.util.UUID;

import org.springframework.data.domain.Page;

<<<<<<< HEAD
import com.hrms.hrm.payroll.dto.DeductionSummaryDTO;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.payroll.dto.PayrollDashboardResponse;
import com.hrms.hrm.payroll.dto.PayrollHistoryResponseDto;
import com.hrms.hrm.payroll.model.Payroll;

public interface PayrollService {

    Payroll generatePayroll(UUID employeeId, int month, int year);

    Page<PayrollHistoryResponseDto> getPayrollHistory(int page, int size);

    PayrollDashboardResponse getDashboard(int year);

    PayrollDashboardResponse getEmployeeDashboard(UUID employeeId, int year);

    void approvePayroll(UUID payrollId);

<<<<<<< HEAD
    List<DeductionSummaryDTO> getEmployeeYearlyDeductionSummary(UUID employeeId, int year);

    List<DeductionSummaryDTO> getEmployeeMonthlyDeductionSummary(UUID employeeId, int month, int year);

    void deletePayroll(UUID payrollId);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
