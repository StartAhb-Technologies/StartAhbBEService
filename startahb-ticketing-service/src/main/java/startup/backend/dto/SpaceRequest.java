package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpaceRequest {
    private String updatedName;
    private String updatedDescription;

    private String icon;

    private String color;
    private List<Long> memberIds;
}