package com.startahb.crm.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TimesheetEntryResponse {

    private Long id;
    private LocalDate workDate;
    private double hoursWorked;
    private String taskDescription;
    private String projectName;
    private String job;
    private String workItem;
}
