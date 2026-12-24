package com.startahb.crm.tracking.entity.timesheet;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="timesheet")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Timesheet {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "project_name")
    private String projectName;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "total_hours", nullable = false)
    private Double totalHours;

    @Enumerated(EnumType.STRING)
    private TimesheetType timesheetType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TimesheetStatus status;

    @Enumerated(EnumType.STRING)
    private Job job;

    private String projectId;

    @Column(name = "work_item")
    private String workItem;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_editable", nullable = false)
    private boolean editable = true;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "rejected_by")
    private String rejectedBy;

    @Column(name="rejected_at")
    private LocalDateTime rejectedAt;
}

