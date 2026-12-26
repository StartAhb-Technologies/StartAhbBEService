package startup.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import startup.backend.repository.CreateSprintRepository;

import java.time.LocalDateTime;

@Data
//@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpaceResponse {
    private final CreateSprintRepository createSprintRepository;
    private Long id;
    private String name;
    private String description;
    private String icon;
    private String color;
    private Long count;
    private Long createdBy;
    private LocalDateTime createdAt;
    private String updatedName;
    private String updatedDescription;
    private int projectCount;
}