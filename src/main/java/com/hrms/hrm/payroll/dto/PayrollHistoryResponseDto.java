package com.hrms.hrm.payroll.dto;

<<<<<<< HEAD
=======
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.payroll.model.Payroll;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import lombok.Builder;
import lombok.Data;

<<<<<<< HEAD
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
@Data
@Builder
public class PayrollHistoryResponseDto {

<<<<<<< HEAD
    private UUID payrollId;
    private UUID employeeId;

    private int month;
    private int year;

    private BigDecimal grossSalary;
    private BigDecimal netSalary;

    private String status;

    private String approvedByName;
    private LocalDateTime approvedAt;

=======
    private Payroll payroll;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private String firstName;
    private String lastName;
    private String designation;
    private String department;
    private String employeeCode;
    private String email;
<<<<<<< HEAD
}
=======

}
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
