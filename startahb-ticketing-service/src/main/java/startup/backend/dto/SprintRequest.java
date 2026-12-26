package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SprintRequest {
    @NotBlank(message = "Space name is mandatory")
    private String Name;
    private String updatedName;
//    @NotNull(message = "Board id is mandatory")
//    private Long boardId;
//
//    @NotBlank(message = "Sprint name is mandatory")
//    private String sprintname;
}