package com.startahb.crm.tracking.dto.request;

import com.startahb.crm.tracking.entity.timesheet.Job;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class TimesheetRequest {
    private String projectName;

    private LocalDate startDate;

    private LocalDate endDate;

    private TimesheetType timesheetType;

    private Job job; // Dev ,test

    private String projectId; // to maintain which entry belongs to which project

    private String description;

    private List<TimesheetEntryRequest> entries;
}