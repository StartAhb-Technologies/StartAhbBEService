package startup.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import startup.backend.enums.LeaveType;

@Data
@AllArgsConstructor
public class LeaveTypeResponse {
    private Long id;
    private LeaveType name;
    private String description;
    private Integer yearlyQuota;
    private Boolean carryForward;
    private Integer maxPerMonth;
    private Boolean active;
}
