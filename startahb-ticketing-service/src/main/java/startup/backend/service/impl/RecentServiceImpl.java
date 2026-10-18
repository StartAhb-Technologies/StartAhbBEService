package startup.backend.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.dto.RecentItemRequest;
import startup.backend.dto.RecentItemResponse;
import startup.backend.entity.RecentItem;
import startup.backend.enums.RecentItemType;
import startup.backend.repository.RecentItemRepository;
import startup.backend.repository.TaskRepository;
import startup.backend.service.RecentService;
import startup.backend.util.JwtTokenUtil;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class RecentServiceImpl implements RecentService {

    private final RecentItemRepository recentItemRepository;
    private final TaskRepository taskRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final HttpServletRequest request;

    @Override
    @Transactional(readOnly = true)
    public List<RecentItemResponse> getRecentItems() {

        Long userId = getCurrentUserId();

        return recentItemRepository
                .findByUserIdOrderByLastAccessedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public RecentItemResponse addOrUpdateRecentItem(RecentItemRequest request) {
        validateRequest(request);
        validateItemExists(request);

        Long userId = getCurrentUserId();

        RecentItem recentItem = recentItemRepository
                .findByUserIdAndItemIdAndItemType(
                        userId,
                        request.getItemId(),
                        request.getItemType()
                )
                .orElseGet(RecentItem::new);

        recentItem.setUserId(userId);
        recentItem.setItemId(request.getItemId());
        recentItem.setItemType(request.getItemType());
        recentItem.setSpaceId(request.getSpaceId());
        recentItem.setLastAccessedAt(Instant.now());

        return toResponse(recentItemRepository.save(recentItem));
    }

    @Override
    public void removeRecentItem(Long itemId, String itemType) {
        if (itemId == null || itemId <= 0) {
            throw new IllegalArgumentException("Item ID must be positive");
        }

        if (itemType == null || itemType.isBlank()) {
            throw new IllegalArgumentException("Item type is required");
        }

        Long userId = getCurrentUserId();

        var type = parseItemType(itemType);

        RecentItem recentItem = recentItemRepository
                .findByUserIdAndItemIdAndItemType(userId, itemId, type)
                .orElseThrow(() -> new IllegalArgumentException("Recent item not found"));

        recentItemRepository.delete(recentItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecentItemResponse> searchRecentItems(String search) {
        Long userId = getCurrentUserId();

        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();

        return recentItemRepository
                .searchRecentItems(userId, normalizedSearch)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecentItemResponse> filterRecentItems(String itemType) {
        Long userId = getCurrentUserId();

        if (itemType == null || itemType.isBlank()) {
            return recentItemRepository
                    .findByUserIdOrderByLastAccessedAtDesc(userId)
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }

        RecentItemType type = parseItemType(itemType);

        return recentItemRepository
                .findByUserIdAndItemTypeOrderByLastAccessedAtDesc(userId, type)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Long getCurrentUserId() {
        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        if (userId == null) {
            throw new IllegalStateException("Authenticated user ID not found in JWT");
        }

        return userId;
    }

    private void validateItemReference(Long itemId, RecentItemType itemType) {
        if (itemId == null || itemId <= 0) {
            throw new IllegalArgumentException("Item ID is required");
        }

        if (itemType == null) {
            throw new IllegalArgumentException("Item Type is required");
        }
    }

    private void validateRequest(RecentItemRequest dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (dto.getItemId() == null || dto.getItemId() <= 0) {
            throw new IllegalArgumentException("Item ID must be positive");
        }

        if (dto.getItemType() == null) {
            throw new IllegalArgumentException("Item type is required");
        }

        if (dto.getSpaceId() != null && dto.getSpaceId() <= 0) {
            throw new IllegalArgumentException("Space ID must be positive");
        }
    }

    private void validateItemExists(RecentItemRequest request) {
        switch (request.getItemType()) {
            case TICKET -> {
                if (!taskRepository.existsById(request.getItemId())) {
                    throw new IllegalArgumentException("Ticket not found: " + request.getItemId());
                }
            }

            case BOARD, SPACE -> {
                // Validate using the corresponding module's service
                // when that module becomes available.
            }
        }
    }

    private RecentItemType parseItemType(String itemType) {
        try {
            return RecentItemType.valueOf(
                    itemType.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid recent item type: " + itemType);
        }
    }

    private RecentItemResponse toResponse(RecentItem item) {
        RecentItemResponse.RecentItemResponseBuilder response =
                RecentItemResponse.builder()
                        .id(item.getId())
                        .itemId(item.getItemId())
                        .itemType(item.getItemType())
                        .spaceId(item.getSpaceId())
                        .lastAccessedAt(item.getLastAccessedAt());

        if (item.getItemType() == RecentItemType.TICKET) {
            taskRepository.findById(item.getItemId())
                    .ifPresent(task -> {
                        response.title(task.getTitle());
                        response.summary(task.getDescription());
                    });
        }

        return response.build();
    }
}
