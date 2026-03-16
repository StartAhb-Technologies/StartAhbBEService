package com.startahb.crm.tracking.entity.timesheet;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(
        name = "timesheet",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_timesheet_user_period",
                columnNames = {"user_id", "start_date", "end_date"}
        )
)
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

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "total_hours", nullable = false)
    private Double totalHours;

    @Enumerated(EnumType.STRING)
    private TimesheetType timesheetType;

    @Column(name = "status", nullable = false)
    private String status;

    @Enumerated(EnumType.STRING)
    private Job job;

    private String projectId;

    @Column(name = "is_editable", nullable = false)
    private boolean editable = true;
}

