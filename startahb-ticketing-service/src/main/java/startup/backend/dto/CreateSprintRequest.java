package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSprintRequest {

    @NotBlank(message = "Space name is required")
    private String spaceName;

    @NotNull(message = "Board ID is required")
    private Long boardId;

    @NotBlank(message = "Sprint name is required")
    private String name;
}