package startup.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.*;
import startup.backend.service.BoardService;
import startup.backend.util.CurrentUserResolver;

import java.util.List;

/**
 * Mounted under /ticket-tasks/boards (rather than a top-level /boards) so it
 * automatically falls under WebSecurityConfig's existing
 * ".requestMatchers("/ticket-tasks/**").hasAnyRole(...)" rule -- no security
 * config changes needed to secure these endpoints.
 */
@RestController
@RequestMapping("/ticket-tasks/boards")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class BoardController {


    private final BoardService boardService;
    private final CurrentUserResolver currentUserResolver;

    // ---------------- BOARDS ----------------

    @PostMapping
    public ResponseEntity<BoardResponse> createBoard(@Valid @RequestBody CreateBoardRequest request) {
        Long userId = currentUserResolver.getCurrentUserId();
        return ResponseEntity.ok(boardService.createBoard(request, userId));
    }

    @GetMapping
    public ResponseEntity<List<BoardResponse>> getAllBoards() {

        return ResponseEntity.ok(boardService.getAllBoards());
    }

    @GetMapping("/{boardId}")
    public ResponseEntity<BoardResponse> getBoard(@PathVariable Long boardId) {
        return ResponseEntity.ok(boardService.getBoard(boardId));
    }

    // ---------------- BACKLOG VIEW (main screen data) ----------------

    @GetMapping("/{boardId}/backlog")
    public ResponseEntity<BacklogResponse> getBacklog(@PathVariable Long boardId) {
        return ResponseEntity.ok(boardService.getBacklog(boardId));
    }

    // ---------------- SPRINTS ----------------

    @PostMapping("/{boardId}/sprints")
    public ResponseEntity<SprintResponse> createSprint(
            @PathVariable Long boardId,
            @Valid @RequestBody CreateSprintRequest request) {
        return ResponseEntity.ok(boardService.createSprint(boardId, request));
    }

    @PatchMapping("/sprints/{sprintId}/start")
    public ResponseEntity<SprintResponse> startSprint(@PathVariable Long sprintId) {
        return ResponseEntity.ok(boardService.startSprint(sprintId));
    }

    @PatchMapping("/sprints/{sprintId}/complete")
    public ResponseEntity<SprintResponse> completeSprint(@PathVariable Long sprintId) {
        return ResponseEntity.ok(boardService.completeSprint(sprintId));
    }

    // ---------------- TASK <-> SPRINT MOVEMENT ----------------

    @PatchMapping("/tasks/{taskId}/move-to-sprint")
    public ResponseEntity<TaskResponse> moveTaskToSprint(
            @PathVariable Long taskId,
            @RequestBody MoveToSprintRequest request) {
        return ResponseEntity.ok(boardService.moveTaskToSprint(taskId, request.getSprintId()));
    }

    @PatchMapping("/tasks/{taskId}/story-points")
    public ResponseEntity<TaskResponse> updateStoryPoints(
            @PathVariable Long taskId,
            @RequestBody UpdateStoryPointsRequest request) {
        return ResponseEntity.ok(boardService.updateStoryPoints(taskId, request.getStoryPoints()));
    }

}
