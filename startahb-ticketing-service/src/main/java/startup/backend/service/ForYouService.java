package startup.backend.service;

import startup.backend.dto.ForYouResponse;
import startup.backend.enums.ForYouFilter;

public interface ForYouService {

    ForYouResponse getForYou(
            Long userId,
            ForYouFilter filter
    );

    void markTaskViewed(
            Long userId,
            Long taskId
    );

    void updateStarred(
            Long userId,
            Long taskId,
            boolean starred
    );

    void markTaskWorkedOn(
            Long userId,
            Long taskId
    );
}