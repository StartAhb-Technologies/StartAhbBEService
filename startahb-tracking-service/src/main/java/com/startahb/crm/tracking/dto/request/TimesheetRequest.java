package com.startahb.crm.tracking.dto.request;

import com.startahb.crm.tracking.entity.timesheet.Job;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimesheetRequest {
    private String projectName;

    private LocalDate startDate;

    private LocalDate endDate;

    private TimesheetType timesheetType;

    private Job job; // Dev ,test

    private String projectId; // to maintain which entry belongs to which project

    private String description;

    private String workItem;

    private List<TimesheetEntryRequest> entries;
}