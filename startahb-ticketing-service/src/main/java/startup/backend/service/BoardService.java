package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.Exception.CustomAccessDeniedException;
import startup.backend.Exception.TaskLifecycleException;
import startup.backend.dto.*;
import startup.backend.entity.Board;
import startup.backend.entity.CreateSprint;
import startup.backend.entity.Space;
import startup.backend.entity.Task;
import startup.backend.enums.TaskStatus;
import startup.backend.repository.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BoardService {

    private final BoardRepository boardRepository;
    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;

    // NEW — needed to validate and integrate with Spaces
    private final SpaceRepository spaceRepository;
    private final SpaceMemberRepository spaceMemberRepository;

    // ---------------- BOARD ----------------

    /**
     * UPDATED: every board must now belong to a space. This is the concrete
     * implementation of "when creating a board, show the option to pick
     * which space it goes into" — the frontend sends spaceId (chosen from a
     * dropdown of the user's spaces), and this method:
     *   1) confirms that space actually exists
     *   2) confirms the current user is a member of it (you can't drop a
     *      board into a space you don't belong to)
     *   3) stamps the board with that spaceId
     */
    public BoardResponse createBoard(CreateBoardRequest request, Long userId) {
        String prefix = request.getKeyPrefix().trim().toUpperCase();

        if (boardRepository.existsByKeyPrefix(prefix)) {
            throw new RuntimeException("A board with key prefix '" + prefix + "' already exists");
        }

        Space space = spaceRepository.findById(request.getSpaceId())
                .orElseThrow(() -> new RuntimeException("Space not found: " + request.getSpaceId()));

        boolean isMember = spaceMemberRepository.existsBySpaceIdAndUserId(space.getId(), userId);
        if (!isMember) {
            throw new CustomAccessDeniedException("You must be a member of this space to create a board in it");
        }

        Board board = Board.builder()
                .name(request.getName())
                .keyPrefix(prefix)
                .spaceId(space.getId())
                .createdBy(userId)
                .build();

        return mapBoard(boardRepository.save(board));
    }

    public List<BoardResponse> getAllBoards() {
        return boardRepository.findAll().stream()
                .map(this::mapBoard)
                .collect(Collectors.toList());
    }

    public BoardResponse getBoard(Long boardId) {
        return mapBoard(findBoardOrThrow(boardId));
    }

    /**
     * NEW — powers GET /ticket-tasks/spaces/{spaceId}/boards, i.e. "show me
     * every board inside this space" (the other half of the integration:
     * not just picking a space when creating a board, but browsing a
     * space's boards afterwards).
     */
    public List<BoardResponse> getBoardsBySpace(Long spaceId) {
        return boardRepository.findBySpaceId(spaceId).stream()
                .map(this::mapBoard)
                .collect(Collectors.toList());
    }

    // ---------------- SPRINT ----------------

    public SprintResponse createSprint(Long boardId, CreateSprintRequest request) {
        findBoardOrThrow(boardId);

        CreateSprint sprint = CreateSprint.builder()
                .boardId(boardId)
                .spaceName(request.getName())
//                .goal(request.getGoal())
//                .startDate(request.getStartDate())
//                .endDate(request.getEndDate())
//                .status(SprintStatus.FUTURE)
                .build();

        return mapSprint(sprintRepository.save(sprint));
    }

    public SprintResponse startSprint(Long sprintId) {
        CreateSprint sprint = findSprintOrThrow(sprintId);

//        if (sprint.getStatus() == SprintStatus.ACTIVE) {
//            throw new RuntimeException("Sprint is already active");
//        }
//        if (sprint.getStatus() == SprintStatus.COMPLETED) {
//            throw new RuntimeException("Cannot restart a completed sprint");
//        }
//
//        sprint.setStatus(SprintStatus.ACTIVE);
        return mapSprint(sprintRepository.save(sprint));
    }

    public SprintResponse completeSprint(Long sprintId) {
        CreateSprint sprint = findSprintOrThrow(sprintId);

//        if (sprint.getStatus() != SprintStatus.ACTIVE) {
//            throw new RuntimeException("Only an active sprint can be completed");
//        }
//
//        sprint.setStatus(SprintStatus.COMPLETED);
        return mapSprint(sprintRepository.save(sprint));
    }

    // ---------------- BACKLOG VIEW (main screen) ----------------

    public BacklogResponse getBacklog(Long boardId) {
        Board board = findBoardOrThrow(boardId);

        List<CreateSprint> sprints = sprintRepository.findByBoardIdOrderByIdAsc(boardId);

        List<BacklogResponse.SprintGroup> sprintGroups = sprints.stream()
//                .sorted(Comparator.comparing(Sprint::getStatus))
                .map(sprint -> {
                    List<Task> tasks = taskRepository.findBySprintIdOrderByTaskNumberAsc(sprint.getId());
                    return BacklogResponse.SprintGroup.builder()
                            .sprintId(sprint.getId())
                            .name(sprint.getSpaceName())
//                            .goal(sprint.getGoal())
//                            .startDate(sprint.getStartDate())
//                            .endDate(sprint.getEndDate())
//                            .status(sprint.getStatus())
                            .statusSummary(buildStatusSummary(tasks))
                            .tasks(tasks.stream().map(t -> mapTask(t, board)).collect(Collectors.toList()))
                            .build();
                })
                .collect(Collectors.toList());

        List<Task> backlogTasks = taskRepository.findByBoardIdAndSprintIdIsNullOrderByTaskNumberAsc(boardId);

        BacklogResponse.BacklogGroup backlogGroup = BacklogResponse.BacklogGroup.builder()
                .tasks(backlogTasks.stream().map(t -> mapTask(t, board)).collect(Collectors.toList()))
                .build();

        return BacklogResponse.builder()
                .board(mapBoard(board))
                .sprints(sprintGroups)
                .backlog(backlogGroup)
                .build();
    }

    // ---------------- TASK <-> SPRINT MOVEMENT ----------------

    public TaskResponse moveTaskToSprint(Long taskId, Long sprintId) {
        Task task = findTaskOrThrow(taskId);

        if (task.getBoardId() == null) {
            throw new RuntimeException("Task is not on a board and cannot be placed into a sprint");
        }

        if (sprintId != null) {
            CreateSprint sprint = findSprintOrThrow(sprintId);
            if (!sprint.getBoardId().equals(task.getBoardId())) {
                throw new RuntimeException("Sprint does not belong to the same board as the task");
            }
        }

        task.setSprintId(sprintId);
        Task saved = taskRepository.save(task);
        Board board = boardRepository.findById(saved.getBoardId()).orElse(null);
        return mapTask(saved, board);
    }

    public TaskResponse updateStoryPoints(Long taskId, Integer storyPoints) {
        Task task = findTaskOrThrow(taskId);
        task.setStoryPoints(storyPoints);
        Task saved = taskRepository.save(task);
        Board board = saved.getBoardId() != null ? boardRepository.findById(saved.getBoardId()).orElse(null) : null;
        return mapTask(saved, board);
    }

    // ---------------- TASK KEY GENERATION ----------------

    public Long generateNextTaskNumber(Long boardId) {
        return taskRepository.findMaxTaskNumberForBoard(boardId).orElse(0L) + 1;
    }

    public Board findBoardOrThrow(Long boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("Board not found: " + boardId));
    }

    // ---------------- HELPERS ----------------

    private CreateSprint findSprintOrThrow(Long sprintId) {
        return sprintRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException("Sprint not found: " + sprintId));
    }

    private Task findTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> TaskLifecycleException.taskAlreadyClosed("Task not found"));
    }

    private BacklogResponse.StatusSummary buildStatusSummary(List<Task> tasks) {
        long toDo = tasks.stream().filter(t -> t.getStatus() == TaskStatus.TO_DO).count();
        long inProgress = tasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long done = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.IN_REVIEW || t.getStatus() == TaskStatus.COMPLETE)
                .count();
        return BacklogResponse.StatusSummary.builder()
                .toDo(toDo).inProgress(inProgress).done(done)
                .build();
    }

    private BoardResponse mapBoard(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .name(board.getName())
                .keyPrefix(board.getKeyPrefix())
                .spaceId(board.getSpaceId())   // NEW — was silently dropped before
                .createdBy(board.getCreatedBy())
                .createdAt(board.getCreatedAt())
                .build();
    }

    private SprintResponse mapSprint(CreateSprint sprint) {
        return SprintResponse.builder()
                .id(sprint.getId())
                .boardId(sprint.getBoardId())
                .name(sprint.getSpaceName())
//                .goal(sprint.getGoal())
//                .startDate(sprint.getStartDate())
//                .endDate(sprint.getEndDate())
//                .status(sprint.getStatus())
                .build();
    }

    TaskResponse mapTask(Task task, Board board) {
        String key = (board != null && task.getTaskNumber() != null)
                ? board.getKeyPrefix() + "-" + task.getTaskNumber()
                : null;

        return TaskResponse.builder()
                .id(task.getId())
                .key(key)
                .parentId(task.getParentId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .type(task.getType())
                .assignedTo(task.getAssignedTo())
                .createdBy(task.getCreatedBy())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .boardId(task.getBoardId())
                .sprintId(task.getSprintId())
                .storyPoints(task.getStoryPoints())
                .version(task.getVersion())
                .labels(task.getLabels())
                .build();
    }
}
