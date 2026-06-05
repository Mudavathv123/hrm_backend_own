package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
<<<<<<< HEAD
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "users")
<<<<<<< HEAD
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "employee_ref_id")
    @JsonIgnore
    private Employee employee;

    private String username;

    @Email
    private String email;

    private String password;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Builder.Default
    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    private String phone;

    @Column(name = "reset_token")
    private String resetToken;

    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;

<<<<<<< HEAD
    private String fcmToken;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @Enumerated(EnumType.STRING)
    private Role role;

    public enum Role {
        ROLE_ADMIN,
        ROLE_HR,
        ROLE_EMPLOYEE,
        ROLE_MANAGER,
        ROLE_TEAM_LEADER,
        ROLE_MANAGEMENT 
    }
}
