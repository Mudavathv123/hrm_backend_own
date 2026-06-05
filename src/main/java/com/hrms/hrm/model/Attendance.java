package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "attendance", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "employee_id", "date" })
})
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonBackReference
    private Employee employee;

    private LocalDate date;

    @Column(name = "check_in_time", columnDefinition = "TIMESTAMP")
    private Instant checkInTime;

    @Column(name = "check_out_time", columnDefinition = "TIMESTAMP")
    private Instant checkOutTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", length = 30)
    private AttendanceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode")
    @Builder.Default
    private WorkMode workMode = WorkMode.OFFICE;

    @Column(name = "hours_worked")
    private Long hoursWorked;

    @Column(name = "minutes_worked")
    private Long minutesWorked;

    @Column(name = "work_time")
    private String workedTime;

    @Column(name = "total_minutes")
    private Long totalMinutes;

    @Column(name = "breaks_minutes")
    private Long breakMinutes;

    @Column(name = "overtime_minutes")
    private Long overtimeMinutes;

    private Boolean lateLogin;

<<<<<<< HEAD
    @Builder.Default
    private Boolean late = false;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private Double latitude;
    private Double longitude;
    private String locationName;
    private Boolean isValidLocation;

    public enum AttendanceStatus {
        PRESENT,
        ABSENT,
        HALF_DAY,
<<<<<<< HEAD
        ONLINE,
        ON_LEAVE,
        WEEKEND,
        HOLIDAY,
        HALF_DAY_LEAVE,
        HALF_DAY_BOTH,
        HALF_DAY_PRESENT,
        UNPAID,
        HALF_DAY_AFTERNOON,
        HALF_DAY_MORNING
=======
        LATE,
        ONLINE,
        ON_LEAVE,
        WEEKEND,
        HOLIDAY
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    public enum WorkMode {
        OFFICE,
        WFH
    }

}
