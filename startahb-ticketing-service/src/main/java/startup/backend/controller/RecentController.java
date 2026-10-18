package startup.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.RecentItemRequest;
import startup.backend.dto.RecentItemResponse;
import startup.backend.service.RecentService;

import java.util.List;

@RestController
@RequestMapping("/api/recent")
@RequiredArgsConstructor
public class RecentController {

    private final RecentService recentService;

    @GetMapping
    public ResponseEntity<List<RecentItemResponse>> getRecentItems() {
        return ResponseEntity.ok(recentService.getRecentItems());
    }

    @PostMapping
    public ResponseEntity<RecentItemResponse> addOrUpdateRecentItem(@Valid @RequestBody RecentItemRequest request) {
        RecentItemResponse response = recentService.addOrUpdateRecentItem(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{itemType}/{itemId}")
    public ResponseEntity<Void> removeRecentItem(@PathVariable Long itemId, @PathVariable String itemType) {
        recentService.removeRecentItem(itemId, itemType);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecentItemResponse>> searchRecentItems(
            @RequestParam(required = false) String query) {

        return ResponseEntity.ok(recentService.searchRecentItems(query));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<RecentItemResponse>> filterRecentItems(
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(recentService.filterRecentItems(type));
    }
}
