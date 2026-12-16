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

//@Table(
//        name = "timesheet",
//        uniqueConstraints = @UniqueConstraint(
//                name = "uk_timesheet_user_period",
//                columnNames = {"user_id", "start_date", "end_date"}
//        )
//)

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

    @Column(name = "is_editable", nullable = false)
    private boolean editable = true;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "rejected_by")
    private String rejectedBy;

    @Column(name="rejected_at")
    private LocalDateTime rejectedAt;
}

