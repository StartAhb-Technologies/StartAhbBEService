package com.startahb.crm.employee.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "employee_audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(nullable = false)
    private String action; // e.g. MANAGER_REASSIGNED

    @Column(name = "old_manager_id")
    private Long oldManagerId;

    @Column(name = "new_manager_id", nullable = false)
    private Long newManagerId;

    @Column(name = "performed_by")
    private Long performedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}