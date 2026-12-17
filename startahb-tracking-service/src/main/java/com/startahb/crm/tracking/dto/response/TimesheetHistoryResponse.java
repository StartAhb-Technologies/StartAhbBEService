package com.startahb.crm.tracking.dto.response;

import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimesheetHistoryResponse {
    private Long id;
    private Long userId;
    private String employeeName;
    private String projectName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalHours;
    private TimesheetType timesheetType;
    private String status;
    private String rejectionReason;
    private String rejectedBy;
    private LocalDateTime rejectedAt;
}
