package startup.backend.service;

import startup.backend.dto.RecentItemRequest;
import startup.backend.dto.RecentItemResponse;
import startup.backend.enums.RecentItemType;

import java.util.List;

public interface RecentService {

    List<RecentItemResponse> getRecentItems();

    RecentItemResponse addOrUpdateRecentItem(RecentItemRequest request);

    void removeRecentItem(Long itemId, String itemType);

    List<RecentItemResponse> searchRecentItems(String search);

    List<RecentItemResponse> filterRecentItems(String itemType);
}
