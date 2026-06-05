    package com.hrms.hrm.model;

    import jakarta.persistence.*;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;

<<<<<<< HEAD
    import java.time.DayOfWeek;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    import java.time.LocalDate;
    import java.util.UUID;

    @Entity
    @Table(name = "leaves")
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public class Leave {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "employee_id", nullable = false)
        private Employee employee;

        @Column(nullable = false)
        private LocalDate startDate;

        @Column(nullable = false)
        private LocalDate endDate;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private LeaveType leaveType;

        @Column(length = 500)
        private String reason;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private LeaveStatus status;

        @Column(length = 500)
        private String managerComment;

        @Column(nullable = false)
        private LocalDate appliedOn;

        private LocalDate actionOn;

        @Column(nullable = false)
<<<<<<< HEAD
        private double  days;

        @Column(name = "is_half_day")
        @Builder.Default
        private Boolean halfDay = false;

        @Column(name = "action_by_id")
        private UUID actionById;

        @Column(name = "action_by_name")
        private String actionByName;

        @Enumerated(EnumType.STRING)
        @Column(name = "half_day_type")
        private HalfDayType halfDayType;

        public enum HalfDayType {
            MORNING,
            AFTERNOON
        }
=======
        private int days;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        public enum LeaveType {
            SICK,
            CASUAL,
            ANNUAL,
            UNPAID,
            PAID,
            MATERNITY,
            PATERNITY,
            OTHER
        }

        public enum LeaveStatus {
            PENDING,
            APPROVED,
            REJECTED,
            CANCELLED
        }

<<<<<<< HEAD
        private int calculateWorkingDays(LocalDate start, LocalDate end) {

            int count = 0;

            for(LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

                if(date.getDayOfWeek() != DayOfWeek.SATURDAY &&
                        date.getDayOfWeek() != DayOfWeek.SUNDAY) {

                    count++;
                }
            }

            return count;
        }
//
//        @PrePersist
//        @PreUpdate
//        public void calculateDays() {
//
//            if(startDate != null && endDate != null) {
//                this.days = calculateWorkingDays(startDate, endDate);
//            }
//        }
=======
        @PrePersist
        @PreUpdate
        public void calculateDays() {
            if(startDate != null && endDate !=null) {
                this.days = (int) (endDate.toEpochDay() - startDate.toEpochDay() + 1);
            }
        }
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }
