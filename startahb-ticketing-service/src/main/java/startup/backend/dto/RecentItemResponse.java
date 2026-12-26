package startup.backend.dto;

import lombok.Builder;
import lombok.Getter;
import startup.backend.enums.RecentItemType;

import java.time.Instant;

@Getter
@Builder
public class RecentItemResponse {

    private Long id;
    private Long itemId;
    private RecentItemType itemType;
    private String title;
    private String issueKey;
    private String summary;
    private Long spaceId;
    private String spaceName;
    private Instant lastAccessedAt;
    private String navigationUrl;
}
