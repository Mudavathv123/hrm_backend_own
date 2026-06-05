package com.hrms.hrm.payroll.service.impl;

<<<<<<< HEAD
import java.io.File;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
<<<<<<< HEAD
import java.util.Optional;
import java.util.UUID;

import com.hrms.hrm.repository.*;
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.util.FileUtils;
=======
import java.util.UUID;

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.hrms.hrm.error.PayrollException;
import com.hrms.hrm.error.PayslipGenerationException;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.Leave;
import com.hrms.hrm.model.User;
import com.hrms.hrm.payroll.config.MonthlyPayslipPdfGenerator;
import com.hrms.hrm.payroll.dto.DashboardStats;
<<<<<<< HEAD
import com.hrms.hrm.payroll.dto.DeductionSummaryDTO;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.payroll.dto.PayrollDashboardResponse;
import com.hrms.hrm.payroll.dto.PayrollHistoryResponseDto;
import com.hrms.hrm.payroll.dto.PieChartDTO;
import com.hrms.hrm.payroll.dto.SalaryTrendDTO;
import com.hrms.hrm.payroll.model.EmployeeBankDetails;
import com.hrms.hrm.payroll.model.PaySlip;
import com.hrms.hrm.payroll.model.Payroll;
import com.hrms.hrm.payroll.model.Payroll.PayrollStatus;
import com.hrms.hrm.payroll.model.PayrollDeduction;
import com.hrms.hrm.payroll.model.SalaryStructure;
import com.hrms.hrm.payroll.repository.PayrollDeductionRepository;
import com.hrms.hrm.payroll.repository.PayrollRepository;
import com.hrms.hrm.payroll.repository.PayslipRepository;
import com.hrms.hrm.payroll.repository.SalaryStructureRepository;
import com.hrms.hrm.payroll.service.PayrollService;
<<<<<<< HEAD
=======
import com.hrms.hrm.repository.AttendanceRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.LeaveRepository;
import com.hrms.hrm.repository.UserRepository;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
<<<<<<< HEAD
import org.springframework.web.multipart.MultipartFile;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PayrollServiceImpl implements PayrollService {

        private final PayrollRepository payrollRepository;
        private final SalaryStructureRepository salaryStructureRepository;
        private final AttendanceRepository attendanceRepository;
        private final LeaveRepository leaveRepository;
        private final PayrollDeductionRepository payrollDeductionRepository;
        private final PayslipRepository payslipRepository;
        private final MonthlyPayslipPdfGenerator payslipPdfGenerator;
        private final EmployeeRepository employeeRepository;
        private final UserRepository userRepository;
<<<<<<< HEAD
        private final EmailService emailService;
        private final FileStorageService fileStorageService;
        private final HolidayRepository holidayRepository;

        // private static final int WORKING_DAYS = 22;
=======

        private static final int WORKING_DAYS = 22;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        @Override
        public Payroll generatePayroll(UUID employeeId, int month, int year) {

                payrollRepository.findByEmployeeIdAndMonthAndYear(employeeId, month, year)
                                .ifPresent(p -> {
                                        throw new PayrollException("Payroll already generated for employee for " + month
                                                        + "/" + year);
                                });

                SalaryStructure salary = salaryStructureRepository.findByEmployeeId(employeeId)
                                .orElseThrow(() -> new ResourceNotFoundException("Salary structure not found"));

                Employee employee = employeeRepository.findById(employeeId)
                                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

                LocalDate monthStart = LocalDate.of(year, month, 1);
                LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

                /* ================= ATTENDANCE ================= */

                int presentDays = attendanceRepository.countPresentDays(employeeId, month, year);

<<<<<<< HEAD
                int paidLeaveDays = leaveRepository.sumLeaveDaysByTypes(
                        employeeId,
                        List.of(Leave.LeaveType.PAID, Leave.LeaveType.SICK,Leave.LeaveType.CASUAL),
                        Leave.LeaveStatus.APPROVED,
                        monthStart,
                        monthEnd);
=======
                int paidLeaveDays = leaveRepository.sumLeaveDays(
                                employeeId,
                                Leave.LeaveType.PAID,
                                Leave.LeaveStatus.APPROVED,
                                monthStart,
                                monthEnd);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                int unpaidLeaveDays = leaveRepository.sumLeaveDays(
                                employeeId,
                                Leave.LeaveType.UNPAID,
                                Leave.LeaveStatus.APPROVED,
                                monthStart,
                                monthEnd);

<<<<<<< HEAD
                int weekendDays = calculateWeekendDays(monthStart, monthEnd);

                int holidayDays = holidayRepository.countHolidaysBetween(monthStart, monthEnd);

                int paidDays = presentDays + paidLeaveDays + weekendDays + holidayDays;
=======
                int paidDays = presentDays + paidLeaveDays;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                if (paidDays <= 0) {
                        throw new PayrollException("Payroll cannot be generated when Paid Days is 0");
                }

<<<<<<< HEAD
                // int totalWorkingDaysInMonth = WORKING_DAYS;

                // int totalWorkingDaysInMonth = monthStart.lengthOfMonth();

                int totalWorkingDaysInMonth = calculateWorkingDays(monthStart, monthEnd);

                if (paidDays > totalWorkingDaysInMonth) {
                        paidDays = totalWorkingDaysInMonth;
                }

                int lopDays = totalWorkingDaysInMonth - paidDays;
=======
                int totalWorkingDaysInMonth = monthStart.lengthOfMonth();

                int lopDays = Math.max(0, totalWorkingDaysInMonth - paidDays);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                if (lopDays < 0) {
                        lopDays = 0;
                }

                /* ================= SALARY ================= */

<<<<<<< HEAD
=======
                /* ================= SALARY ================= */

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                // 1. Monthly gross
                BigDecimal monthlyGross = salary.getBasic()
                                .add(salary.getHra())
                                .add(salary.getAllowance());

                // 2. Per day salary
                BigDecimal perDaySalary = monthlyGross
                                .divide(BigDecimal.valueOf(totalWorkingDaysInMonth), 4, RoundingMode.HALF_UP);

<<<<<<< HEAD
                // 9. LOP amount (for display only)
                BigDecimal lopAmount = perDaySalary
                                .multiply(BigDecimal.valueOf(lopDays))
                                .setScale(2, RoundingMode.HALF_UP);

                // 3. Earned gross (based on paid days)
                BigDecimal earnedGross = monthlyGross
                                .subtract(lopAmount)
=======
                // 3. Earned gross (based on paid days)
                BigDecimal earnedGross = perDaySalary
                                .multiply(BigDecimal.valueOf(paidDays))
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                                .setScale(2, RoundingMode.HALF_UP);

                // 4. Earned BASIC for PF
                BigDecimal perDayBasic = salary.getBasic()
                                .divide(BigDecimal.valueOf(totalWorkingDaysInMonth), 4, RoundingMode.HALF_UP);

                BigDecimal earnedBasic = perDayBasic
                                .multiply(BigDecimal.valueOf(paidDays))
                                .setScale(2, RoundingMode.HALF_UP);

                // 5. PF
                BigDecimal pf = BigDecimal.ZERO;
<<<<<<< HEAD

                BigDecimal taxPercent = salary.getTaxPercent().max(BigDecimal.ZERO);
                BigDecimal pfPercent = salary.getPfPercent().max(BigDecimal.ZERO);

                if (salary.getPfPercent().compareTo(BigDecimal.ZERO) > 0) {
                        pf = earnedBasic
                                        .multiply(pfPercent)
=======
                if (salary.getPfPercent().compareTo(BigDecimal.ZERO) > 0) {
                        pf = earnedBasic
                                        .multiply(salary.getPfPercent())
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                }

                // 6. Tax
                BigDecimal tax = earnedGross
<<<<<<< HEAD
                                .multiply(taxPercent)
=======
                                .multiply(salary.getTaxPercent())
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

                // 7. Total deductions (NO LOP HERE)
                BigDecimal totalDeductions = pf.add(tax);

                // 8. Net salary
                BigDecimal netSalary = earnedGross
                                .subtract(totalDeductions)
                                .setScale(2, RoundingMode.HALF_UP);

<<<<<<< HEAD
=======
                // 9. LOP amount (for display only)
                BigDecimal lopAmount = monthlyGross.subtract(earnedGross);

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                /* ================= PAYROLL ENTITY ================= */

                Payroll payroll = new Payroll();
                payroll.setEmployeeId(employeeId);
                payroll.setMonth(month);
                payroll.setYear(year);
                payroll.setPayPeriodStart(monthStart);
                payroll.setPayPeriodEnd(monthEnd);

<<<<<<< HEAD
                payroll.setTotalWorkingDays(totalWorkingDaysInMonth);
                payroll.setWorkingDays(paidDays);
                payroll.setLopDays(lopDays);
=======
                payroll.setTotalWorkingDays(WORKING_DAYS);
                payroll.setWorkingDays(presentDays + paidLeaveDays);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                payroll.setPresentDays(presentDays);
                payroll.setPaidLeaveDays(paidLeaveDays);
                payroll.setUnpaidLeaveDays(unpaidLeaveDays);
                payroll.setPaidDays(paidDays);

                // Salary snapshot
                payroll.setBasicSalary(salary.getBasic());
                payroll.setHra(salary.getHra());
                payroll.setAllowance(salary.getAllowance());

                payroll.setGrossSalary(earnedGross);
                payroll.setTotalDeductions(totalDeductions);
                payroll.setLopAmount(lopAmount);
                payroll.setArrears(BigDecimal.ZERO);
                payroll.setNetSalary(netSalary);

                /* ===== Bank & Statutory Snapshot (FIXED) ===== */
                if (employee.getBankDetails() != null) {
                        EmployeeBankDetails bank = employee.getBankDetails();

                        payroll.setBankName(bank.getBankName());
                        payroll.setBankAccountNumber(bank.getAccountNumber());
                        payroll.setIfscCode(bank.getIfscCode());

                        payroll.setUanNumber(bank.getUan());
                        // PAN optional if you add to Payroll later
                }

                payroll.setStatus(PayrollStatus.GENERATED);
                payroll = payrollRepository.save(payroll);

                /* ================= DEDUCTIONS ================= */

                if (pf.compareTo(BigDecimal.ZERO) > 0) {
                        saveDeduction(payroll, "PF", pf);
                }

                if (tax.compareTo(BigDecimal.ZERO) > 0) {
                        saveDeduction(payroll, "TAX", tax);
                }

                if (lopAmount.compareTo(BigDecimal.ZERO) > 0) {
                        saveDeduction(payroll, "LOSS_OF_PAY", lopAmount);
                }

                /* ================= PAYSLIP ================= */

                List<PayrollDeduction> deductions = payrollDeductionRepository.findByPayrollId(payroll.getId());

                try {
<<<<<<< HEAD

                        BigDecimal basicYtd = payrollRepository.getBasicYTD(employeeId, year, month);
                        BigDecimal hraYtd = payrollRepository.getHraYTD(employeeId, year, month);
                        BigDecimal allowanceYtd = payrollRepository.getAllowanceYTD(employeeId, year, month);

                        // if no previous payroll exists, start YTD with current values
                        basicYtd = (basicYtd != null ? basicYtd : BigDecimal.ZERO).add(payroll.getBasicSalary());
                        hraYtd = (hraYtd != null ? hraYtd : BigDecimal.ZERO).add(payroll.getHra());
                        allowanceYtd = (allowanceYtd != null ? allowanceYtd : BigDecimal.ZERO).add(payroll.getAllowance());

                        String localPath = payslipPdfGenerator.generatePayslip(
                                payroll, salary, deductions,
                                basicYtd, hraYtd, allowanceYtd);

                        File pdfFile = new File(localPath);

                        MultipartFile multipartFile = FileUtils.convertToMultipartFile(pdfFile);

                        // upload to S3 documents folder
                        String s3Key = fileStorageService.uploadFile(multipartFile, "payslips");

                        PaySlip slip = new PaySlip();
                        slip.setPayroll(payroll);
                        slip.setPdfUrl(s3Key);

                        payslipRepository.save(slip);

                } catch (Exception e) {
                        log.error("Payslip generation failed for employee {} month {} year {}",
                                employeeId, month, year, e);
=======
                        String pdfPath = payslipPdfGenerator.generatePayslip(
                                        payroll, salary, deductions);

                        PaySlip slip = new PaySlip();
                        slip.setPayroll(payroll);
                        slip.setPdfUrl(pdfPath);
                        payslipRepository.save(slip);

                } catch (Exception e) {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        throw new PayslipGenerationException("Payslip PDF generation failed", e);
                }

                return payroll;
        }

        private void saveDeduction(Payroll payroll, String type, BigDecimal amount) {
                PayrollDeduction d = new PayrollDeduction();
                d.setPayroll(payroll);
                d.setDeductionType(type);
                d.setAmount(amount);
                payrollDeductionRepository.save(d);
        }

        @Override
        public Page<PayrollHistoryResponseDto> getPayrollHistory(int page, int size) {

                Pageable pageable = PageRequest.of(page, size);
                Page<Payroll> payrollPage = payrollRepository.findAll(pageable);

                return payrollPage.map(payroll -> {

                        Employee employee = employeeRepository.findById(payroll.getEmployeeId())
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Employee not found with id: " + payroll.getEmployeeId()));

                        return PayrollHistoryResponseDto.builder()
<<<<<<< HEAD
                                .payrollId(payroll.getId())
                                .employeeId(payroll.getEmployeeId())
                                .month(payroll.getMonth())
                                .year(payroll.getYear())
                                .grossSalary(payroll.getGrossSalary())
                                .netSalary(payroll.getNetSalary())
                                .status(payroll.getStatus().name())
                                .approvedAt(payroll.getApprovedAt())

                                .approvedByName(
                                        payroll.getApprovedBy() != null
                                                ? payroll.getApprovedBy().getUsername()
                                                : null
                                )

                                .firstName(employee.getFirstName())
                                .lastName(employee.getLastName())
                                .email(employee.getEmail())
                                .employeeCode(employee.getEmployeeId())
                                .department(employee.getDepartment().getName())
                                .designation(employee.getDesignation())
                                .build();
=======
                                        .payroll(payroll)
                                        .firstName(employee.getFirstName())
                                        .lastName(employee.getLastName())
                                        .email(employee.getEmail())
                                        .employeeCode(employee.getEmployeeId())
                                        .department(employee.getDepartment().getName())
                                        .designation(employee.getDesignation())
                                        .build();
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                });
        }

        @Override
        public PayrollDashboardResponse getDashboard(int year) {
                List<Payroll> payrolls = payrollRepository.findByYear(year);

                long totalEmployees = payrolls.stream()
                                .map(Payroll::getEmployeeId)
                                .distinct()
                                .count();

                long pendingApprovals = payrolls.stream()
                                .filter(p -> p.getStatus() == PayrollStatus.PENDING_APPROVAL)
                                .count();

                double totalPaid = payrolls.stream()
                                .mapToDouble(p -> Math.max(p.getNetSalary().doubleValue(), 0))
                                .sum();

                DashboardStats stats = DashboardStats.builder()
                                .totalEmployees(totalEmployees)
                                .totalPayrolls(payrolls.size())
                                .pendingApprovals(pendingApprovals)
                                .totalPaid(totalPaid)
                                .build();

                SalaryTrendDTO firstHalf = buildTrend(payrolls, 1, 6, "Jan-Jun");
                SalaryTrendDTO secondHalf = buildTrend(payrolls, 7, 12, "Jul-Dec");

                BigDecimal grossTotal = payrolls.stream()
                                .map(Payroll::getGrossSalary)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal totalDeductions = payrolls.stream()
                                .map(Payroll::getTotalDeductions)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                List<PieChartDTO> pie = List.of(
                                new PieChartDTO("Gross Salary", grossTotal.doubleValue()),
                                new PieChartDTO("Deductions", totalDeductions.doubleValue()));

                return PayrollDashboardResponse.builder()
                                .stats(stats)
                                .trends(List.of(firstHalf, secondHalf))
                                .salaryDistribution(pie)
                                .build();
        }

        private SalaryTrendDTO buildTrend(
                        List<Payroll> payrolls,
                        int startMonth,
                        int endMonth,
                        String label) {
                BigDecimal salary = payrolls.stream()
                                .filter(p -> p.getMonth() >= startMonth && p.getMonth() <= endMonth)
                                .map(Payroll::getGrossSalary)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tax = payrolls.stream()
                                .filter(p -> p.getMonth() >= startMonth && p.getMonth() <= endMonth)
                                .map(Payroll::getTotalDeductions)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                return SalaryTrendDTO.builder()
                                .period(label)
                                .salary(salary)
                                .tax(tax)
                                .build();
        }

        @Override
        public PayrollDashboardResponse getEmployeeDashboard(UUID employeeId, int year) {

                List<Payroll> payrolls = payrollRepository.findByEmployeeIdAndYear(employeeId, year);

                double totalPaid = payrolls.stream()
                                .mapToDouble(p -> Math.max(p.getNetSalary().doubleValue(), 0))
                                .sum();

                long totalPayrolls = payrolls.size();

                long pendingApprovals = 0;

                DashboardStats stats = DashboardStats.builder()
                                .totalEmployees(1)
                                .totalPayrolls(totalPayrolls)
                                .pendingApprovals(pendingApprovals)
                                .totalPaid(totalPaid)
                                .build();

                SalaryTrendDTO firstHalf = buildTrend(payrolls, 1, 6, "Jan-Jun");
                SalaryTrendDTO secondHalf = buildTrend(payrolls, 7, 12, "Jul-Dec");

                BigDecimal grossTotal = payrolls.stream()
                                .map(Payroll::getGrossSalary)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal totalDeductions = payrolls.stream()
                                .map(Payroll::getTotalDeductions)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                List<PieChartDTO> pie = List.of(
                                new PieChartDTO("Gross Salary", grossTotal.doubleValue()),
                                new PieChartDTO("Deductions", totalDeductions.doubleValue()));

                return PayrollDashboardResponse.builder()
                                .stats(stats)
                                .trends(List.of(firstHalf, secondHalf))
                                .salaryDistribution(pie)
                                .build();
        }

        @Override
        public void approvePayroll(UUID payrollId) {

                String email = SecurityContextHolder.getContext()
                                .getAuthentication()
                                .getName();

                User approver = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Approver not found"));

                if (!(approver.getRole() == User.Role.ROLE_ADMIN || approver.getRole() == User.Role.ROLE_HR)) {
                        throw new PayrollException("Access denied. Only HR or Admin can approve payroll");

                }

                Payroll payroll = payrollRepository.findById(payrollId)
                                .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));

                if (payroll.getStatus() == PayrollStatus.APPROVED) {
                        throw new IllegalStateException("Payroll already approved");
                }

                payroll.setStatus(PayrollStatus.APPROVED);
                payroll.setApprovedBy(approver);
                payroll.setApprovedAt(LocalDateTime.now());

                payroll.setStatus(PayrollStatus.APPROVED);
                payrollRepository.save(payroll);

                log.info("Payroll {} approved by {}", payrollId, approver.getEmail());

        }

<<<<<<< HEAD

        @Override
        public void deletePayroll(UUID payrollId) {

                Payroll payroll = payrollRepository.findById(payrollId)
                        .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));


                log.warn("Deleting payroll (including PAID): {}", payrollId);

                List<PayrollDeduction> deductions = payrollDeductionRepository.findByPayrollId(payrollId);
                if (!deductions.isEmpty()) {
                        payrollDeductionRepository.deleteAll(deductions);
                }


                Optional<PaySlip> paySlipOpt = payslipRepository.findByPayrollId(payrollId);
                if (paySlipOpt.isPresent()) {
                        PaySlip paySlip = paySlipOpt.get();

                        if (paySlip.getPdfUrl() != null && !paySlip.getPdfUrl().isBlank()) {
                                try {
                                        fileStorageService.deleteFile(paySlip.getPdfUrl());
                                } catch (Exception e) {
                                        log.error("Failed to delete payslip file", e);
                                }
                        }

                        payslipRepository.delete(paySlip);
                }


                payrollRepository.delete(payroll);
        }



        @Override
        public List<DeductionSummaryDTO> getEmployeeYearlyDeductionSummary(UUID employeeId, int year) {

                return payrollDeductionRepository
                                .getYearlyDeductionSummary(employeeId, year);
        }

        @Override
        public List<DeductionSummaryDTO> getEmployeeMonthlyDeductionSummary(
                        UUID employeeId,
                        int month,
                        int year) {

                return payrollDeductionRepository
                                .getMonthlyDeductionSummary(employeeId, month, year);
        }

//        private int calculateWorkingDays(LocalDate start, LocalDate end) {
//
//                int workingDays = 0;
//                LocalDate date = start;
//
//                while (!date.isAfter(end)) {
//
//                        if (!(date.getDayOfWeek().name().equals("SATURDAY")
//                                        || date.getDayOfWeek().name().equals("SUNDAY"))) {
//                                workingDays++;
//                        }
//
//                        date = date.plusDays(1);
//                }
//
//                return workingDays;
//        }


        private int calculateWorkingDays(LocalDate start, LocalDate end) {

                return start.lengthOfMonth();

        }

        private int calculateWeekendDays(LocalDate start, LocalDate end) {

                int weekends = 0;
                LocalDate date = start;

                while (!date.isAfter(end)) {

                        if (date.getDayOfWeek().name().equals("SATURDAY") ||
                                date.getDayOfWeek().name().equals("SUNDAY")) {

                                weekends++;
                        }

                        date = date.plusDays(1);
                }

                return weekends;
        }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
