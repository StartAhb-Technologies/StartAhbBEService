package com.startahb.crm.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TimesheetResponse {

    private Long id;
    private Long userId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalHours;
    private String description;
    private String status;
    private String rejectionReason;

    private String job;
    private String workItem;
    private String timesheetType;
    private boolean editable;
    private String projectId;
    private String projectName;
    private List<LocalDate> lockedDays;

    private List<TimesheetEntryResponse> entries;
}
