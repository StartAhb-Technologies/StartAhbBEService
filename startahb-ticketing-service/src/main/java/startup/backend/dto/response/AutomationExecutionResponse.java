
package startup.backend.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AutomationExecutionResponse {

    private Long id;
    private Long automationId;
    private String status;
    private String mode;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private String resultMessage;
    private String errorMessage;
}
