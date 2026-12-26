package startup.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AutomationSetupRequest {

    @NotNull(message = "Configured value is required")
    private Boolean configured;
}
