package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "chat_reactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_chat_reaction_message_employee",
                        columnNames = {"message_id", "employee_id"}
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatReaction {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(nullable = false, length = 16)
        private String emoji;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "message_id", nullable = false)
        @JsonBackReference("chat-message-reactions")
        private ChatMessage message;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "employee_id", nullable = false)
        @JsonIgnore
        private Employee employee;

        @Transient
        public UUID getEmployeeId() {
                return employee != null ? employee.getId() : null;
        }

        @Transient
        public String getEmployeeName() {
                if (employee == null) {
                        return null;
                }

                return (employee.getFirstName() + " " + employee.getLastName()).trim();
        }
}
