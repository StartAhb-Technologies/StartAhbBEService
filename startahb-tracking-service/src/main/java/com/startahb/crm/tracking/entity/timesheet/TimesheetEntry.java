package com.startahb.crm.tracking.entity.timesheet;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "timesheet_entries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimesheetEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;  //from auth service

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;  // In standered ISO e.g., 2025-06-25  but in get call we need send like "25/06/2025"

    @Column(name = "hours_worked")
    private Double hoursWorked;

    @Column(name = "task_description", length = 500)
    private String taskDescription;

    @Column(name = "project_name")
    private String projectName;

    @Column(name = "work_item")
    private String workItem;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timesheet_id")
    private Timesheet timesheet;
}