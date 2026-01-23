package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ListDTO {
    private Long id;

    @NotBlank(message = "Lists name can't be blank")
    @Size(min = 4 ,max=25)
    private String name;

    private Integer position;

    private Long spaceId;

    List<TaskDTO> tasks;
}