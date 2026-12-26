package startup.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.*;
import startup.backend.service.SpaceService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ticket-tasks/spaces")
@RequiredArgsConstructor
public class SpaceController {

    private final SpaceService spaceService;

    // ---------------- SPACES ----------------


     @GetMapping
     public ResponseEntity<List<SpaceResponse>> getSpaces()
     {
         return ResponseEntity.ok(spaceService.getAllSpacesForCurrentUser());
     }

    @PostMapping
    public ResponseEntity<SpaceResponse> createSpace(@RequestBody SpaceRequest request)
    {
        return ResponseEntity.ok(spaceService.createSpace(request));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpace(@PathVariable Long id) {
        spaceService.deleteSpace(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpaceResponse> updateSpace(
            @PathVariable Long id, 
            @RequestBody SpaceRequest request) {

        SpaceResponse response = spaceService.updateSpace(
                id,
                request.getUpdatedName(),
                request.getUpdatedDescription()
        );

        return ResponseEntity.ok(response);
    }


    // ---------------- SPACE MEMBERS & ASSIGNEES ----------------

    @GetMapping("/{spaceId}/members")
    public ResponseEntity<List<SpaceMemberResponse>> getSpaceMembers(@PathVariable Long spaceId) {
        return ResponseEntity.ok(spaceService.getMembers(spaceId));
    }


    @PostMapping("/{spaceId}/add-member")
    public ResponseEntity<SpaceMemberResponse> addMember(
            @PathVariable Long spaceId,
            @RequestBody AddSpaceMemberRequest request) {

        SpaceMemberResponse response = spaceService.addMember(spaceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{spaceId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long spaceId,
            @PathVariable Long userId) {

        spaceService.removeMember(spaceId, userId);
        return ResponseEntity.noContent().build(); // Returns HTTP 204 No Content on success
    }
//    @DeleteMapping("/{spaceId}/members/{memberId}")
//    public ResponseEntity<Void> removeSpaceMember(
//            @PathVariable Long spaceId,
//            @PathVariable Long memberId) {
//        spaceService.removeMember(spaceId, memberId);
//        return ResponseEntity.noContent().build();
//    }

//    @PostMapping("/tasks/{taskId}/assign-ai")
//    public ResponseEntity<Map<String, Object>> assignTaskWithAI(@PathVariable Long taskId) {
//        // AI assignment coordination logic placeholder
//        return ResponseEntity.ok(spaceService.assignTaskUsingAI(taskId));
//    }
    // ---------------- BOARDS IN A SPACE ----------------

    @GetMapping("/{spaceId}/boards")
    public ResponseEntity<List<BoardResponse>> getBoardsBySpace(@PathVariable Long spaceId) {
        return ResponseEntity.ok(spaceService.getBoardsBySpace(spaceId));
    }

    @PostMapping("/{spaceId}/boards")
    public ResponseEntity<BoardResponse> createBoard(
            @PathVariable Long spaceId,
            @RequestBody BoardResponse request) {
        request.setSpaceId(spaceId);
        return ResponseEntity.status(HttpStatus.CREATED).body(spaceService.createBoard(spaceId, request));
    }

    @DeleteMapping("/{spaceId}/boards/{boardId}")
    public ResponseEntity<Void> deleteBoard(
            @PathVariable Long spaceId,
            @PathVariable Long boardId) {
        spaceService.deleteBoard(spaceId, boardId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{spaceId}/boards/{boardId}")
    public ResponseEntity<BoardResponse> updateBoard(
            @PathVariable Long spaceId,
            @PathVariable Long boardId,
            @RequestBody BoardUpdateRequest request) {

        BoardResponse response = spaceService.updateBoard(
                spaceId,
                boardId,
                request.getUpdatedName(),
                request.getUpdatedKeyPrefix()
        );

        return ResponseEntity.ok(response);
    }

    // ---------------- SPRINTS IN A BOARD ----------------

    @PostMapping("/sprint")
    public ResponseEntity<CreateSprintResponse> createSprint(
            @Valid @RequestBody CreateSprintRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(spaceService.createSprint(request));
    }

    @GetMapping("/sprints/{id}")
    public ResponseEntity<CreateSprintResponse> getSprint(@PathVariable Long id) {
        return ResponseEntity.ok(spaceService.getById(id));
    }

    @GetMapping("/sprints/boards/{boardId}")
    public ResponseEntity<List<CreateSprintResponse>> getAllSprints(
            @PathVariable Long boardId) {

        return ResponseEntity.ok(
                spaceService.getByBoardId(boardId)
        );
    }

    @DeleteMapping("/sprint/delete/{id}")
    public ResponseEntity<Void> deleteSprint(@PathVariable Long id) {
        spaceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/boards/{boardId}/sprints/{sprintId}")
    public ResponseEntity<CreateSprintResponse> updateSprint(
            @PathVariable Long boardId,
            @PathVariable Long sprintId,
            @RequestBody Map<String, String> request) {

        String name = request.get("name");

        CreateSprintResponse response =
                spaceService.updateSprint(
                        boardId,
                        sprintId,
                        name
                );

        return ResponseEntity.ok(response);
    }
}