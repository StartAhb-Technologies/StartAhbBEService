package startup.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import startup.backend.enums.LeaveType;

@Data
public class LeaveTypeRequest {

    @NotNull(message = "Leave type is required")
    private LeaveType name;

    private String description;

    @NotNull @Min(0)
    private Integer yearlyQuota;

    @NotNull
    private Boolean carryForward;

    @Min(0)
    private Integer maxPerMonth;
}
