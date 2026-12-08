package startup.backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardUpdateRequest {
    private String updatedName;
    private String updatedKeyPrefix;
}