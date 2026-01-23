package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class WorkspaceDTO {

    private Long id;

    @NotBlank(message = "work space name can't be blank")
    @Size(min = 4 ,max=25)
    private String name;

    @NotBlank(message = "description can't be blank")
    @Size(min = 15)
    private String description;

    private Long ownerId;

    List<SpaceDTO> spaces;
}