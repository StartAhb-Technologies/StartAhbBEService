package startup.backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityResponse {

    private Long boardId;
    private List<ActivityItem> activities;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ActivityItem {
        private Long workItemId;
        private String title;
        private String action;
        private String status;
        private String priority;
        private String workType;
        private LocalDateTime activityAt;
    }
}
