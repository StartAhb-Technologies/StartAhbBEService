package com.startahb.crm.tracking.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimesheetEntryRequest {

    private Long id;

    private LocalDate workDate;

    private Double hoursWorked;

    private String projectName;

    private String workItem;

    private String taskDescription;
}
