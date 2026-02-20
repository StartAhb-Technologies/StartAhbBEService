package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import startup.backend.entity.Lists;

import java.util.List;

@Data
@Builder
public class SpaceDTO {

    private Long id;

    @NotBlank(message = "Space name can't be blank")
    @Size(min = 4 ,max=25)
    private String name;  // can update


    @NotBlank(message = "Space description can't be blank")
    @Size(min = 4 )
    private String description;// can update

    private Long workspaceId;

    List<ListDTO> lists;
}
