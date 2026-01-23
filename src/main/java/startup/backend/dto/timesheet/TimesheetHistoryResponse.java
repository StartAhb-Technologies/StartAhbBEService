package startup.backend.dto.timesheet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import startup.backend.entity.timesheet.TimesheetType;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimesheetHistoryResponse {
    private Long id;                    // <-- add this
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalHours;
    private TimesheetType timesheetType;
    private String status;
}
