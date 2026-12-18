package com.startahb.crm.tracking.dto.response;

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
public class TimesheetDetailsResponse {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String projectName;
    private String job;
    private String type;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalHours;

    private List<DailyEntry> entries;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyEntry {
        private LocalDate workDate;
        private Double hoursWorked;
        private String projectName;
        private String job;
        private String workItem;
        private String description;
    }
}