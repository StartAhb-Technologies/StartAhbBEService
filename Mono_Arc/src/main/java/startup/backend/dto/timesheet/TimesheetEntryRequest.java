package startup.backend.dto.timesheet;

import lombok.Builder;
import lombok.Data;
import startup.backend.entity.timesheet.Job;

import java.time.LocalDate;

@Data
@Builder
public class TimesheetEntryRequest {

    private LocalDate workDate;  // In standered ISO e.g., 2025-06-25  but in get call we need send like "25/06/2025"

    private Double hoursWorked;
}
