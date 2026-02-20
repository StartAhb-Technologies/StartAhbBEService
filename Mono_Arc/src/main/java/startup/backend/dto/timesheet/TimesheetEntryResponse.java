package startup.backend.dto.timesheet;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TimesheetEntryResponse {

    private LocalDate workDate;

    private Double hoursWorked;

}
