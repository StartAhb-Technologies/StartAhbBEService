package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBoardRequest {

    @NotBlank(message = "Board name is mandatory")
    private String name;

    @NotBlank(message = "Key prefix is mandatory")
    private String keyPrefix;   // e.g. "INA" -> keys like INA-1, INA-2 ...

    @NotNull(message = "spaceId is mandatory — every board must belong to a space")
    private Long spaceId;       // NEW — the frontend should populate this from a
                                 // "choose a space" dropdown when creating a board
}
