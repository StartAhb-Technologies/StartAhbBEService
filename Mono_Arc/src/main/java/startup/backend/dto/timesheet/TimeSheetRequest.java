package startup.backend.dto.timesheet;

import lombok.Builder;
import lombok.Data;
import startup.backend.entity.timesheet.Job;
import startup.backend.entity.timesheet.TimesheetType;

import java.time.LocalDate;
import java.util.List;


@Data
@Builder
public class TimeSheetRequest {

     private LocalDate startDate;

     private LocalDate endDate;

     private TimesheetType timesheetType;

     private Job job; // Dev ,test

     private String projectId;  // to maintain which entry belongs to which project

     private List<TimesheetEntryRequest> entries;
}


//{
//        "timesheetType": "WEEKLY",
//        "startDate": "2025-01-06",
//        "endDate": "2025-01-10",
//        "entries": [
//        { "workDate": "2025-01-06", "hoursWorked": 8 ,"job": "" , "projectId":""},
//         { "workDate": "2025-01-06", "hoursWorked": 8 ,"job": "" , "projectId":""},
//        { "workDate": "2025-01-06", "hoursWorked": 8 ,"job": "" , "projectId":""},
//      ]}


