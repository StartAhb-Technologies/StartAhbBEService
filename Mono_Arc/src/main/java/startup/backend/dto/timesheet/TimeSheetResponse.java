package startup.backend.dto.timesheet;
import lombok.Builder;
import lombok.Data;
import startup.backend.entity.timesheet.TimesheetType;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class TimeSheetResponse {

    private LocalDate startDate;

    private LocalDate endDate; // e.g., 2025-06

    private Double totalHours;

    private TimesheetType timesheetType;

    private List<String> projectDropdown;

    private List<String> jobDropDown;

    private List<TimesheetEntryResponse> entries;

    //  New: Map of each day’s total hours
    private Map<LocalDate, Double> dailyHoursSummary;

    //  New: Whether this timesheet can still be edited
    private boolean editable;
    //  New field
    private List<LocalDate> lockedDays;
}
