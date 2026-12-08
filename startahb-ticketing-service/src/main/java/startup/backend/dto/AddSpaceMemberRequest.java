package startup.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import startup.backend.enums.SpaceMemberRole;

@Data
public class AddSpaceMemberRequest {


    @NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotNull(message = "Role cannot be null")
    private SpaceMemberRole role;
}
