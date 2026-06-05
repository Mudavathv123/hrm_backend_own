package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.hrms.hrm.payroll.model.EmployeeBankDetails;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "employee_info")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String employeeId;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String designation;

<<<<<<< HEAD
    private String gender;
=======
    private Double salary;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    private LocalDate joiningDate;

    private LocalDate dateOfBirth;

    private String address;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDate resignationDate;

    @Column(name = "resignation_reason")
    private String resignationReason;

    @ManyToOne
    @JoinColumn(name = "department_id")
    @JsonBackReference
    private Department department;

    @Column(name = "avatar")
    private String avatar;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Attendance> attendanceList;

    @OneToMany(mappedBy = "receiver", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Notification> receivedNotifications;

    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Notification> sentNotifications;

    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
<<<<<<< HEAD
    @JsonManagedReference
    private EmployeeBankDetails bankDetails;

    @ManyToMany(mappedBy = "assignedEmployees")
    @JsonIgnore
    private java.util.List<Project> assignedProjects;
=======
    private EmployeeBankDetails bankDetails;

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
