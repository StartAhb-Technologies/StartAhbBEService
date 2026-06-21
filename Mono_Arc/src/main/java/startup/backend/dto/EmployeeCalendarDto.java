package startup.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import startup.backend.entity.LeaveRequest;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeCalendarDto{
           // <-- Added

    private List<HolidayDto> holidays;
    private List<LeaveRequest> leaves;
    private Map<String, String> statusMap;
}
