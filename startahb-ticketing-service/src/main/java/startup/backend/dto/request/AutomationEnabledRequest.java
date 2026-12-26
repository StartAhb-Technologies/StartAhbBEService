package startup.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AutomationEnabledRequest {

    @NotNull(message = "Enabled value is required")
    private Boolean enabled;
}
