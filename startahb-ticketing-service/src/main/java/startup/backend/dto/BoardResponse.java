package startup.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BoardResponse {
    private Long id;
    private String name;
    private String keyPrefix;
    private Long spaceId;   // NEW — was silently dropped before, even though the column existed
    private Long createdBy;
    private LocalDateTime createdAt;
    private String updatedName;
    private String updatedKeyPrefix;
}
