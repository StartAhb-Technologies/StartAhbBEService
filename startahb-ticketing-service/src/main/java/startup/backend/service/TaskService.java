package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.Exception.CustomAccessDeniedException;
import startup.backend.Exception.TaskLifecycleException;
import startup.backend.dto.CreateTaskRequest;
import startup.backend.dto.TaskResponse;
import startup.backend.entity.Board;
import startup.backend.entity.Task;
import startup.backend.enums.NotificationType;
import startup.backend.enums.TaskStatus;
import startup.backend.repository.BoardRepository;
import startup.backend.repository.TaskRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskLifecycleService lifecycleService;
    private final NotificationService notificationService;
    private final BoardService boardService;
    private final BoardRepository boardRepository;

    // Create a new task with board and sprint links
    public TaskResponse createTask(CreateTaskRequest request, Long userId) {
        Task parent = null;

        if (request.getParentId() != null) {
            parent = taskRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent task not found"));
        }

        Task.TaskBuilder builder = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription() != null ? request.getDescription() : "")
                .priority(request.getPriority())
                .status(request.getStatus())
                .type(request.getType())
                .parentId(parent != null ? parent.getId() : null)
                .createdBy(userId)
                .assignedTo(request.getAssignedTo())
                .storyPoints(request.getStoryPoints())
                .version(request.getVersion())
                .labels(request.getLabels())
                .sprintId(request.getSprintId());

        Board board = null;

        if (request.getBoardId() != null) {
            board = boardService.findBoardOrThrow(request.getBoardId());
            Long nextNumber = boardService.generateNextTaskNumber(request.getBoardId());
            builder.boardId(request.getBoardId())
                    .taskNumber(nextNumber);
        }

        Task saved = taskRepository.save(builder.build());
        return mapToResponse(saved, board);
    }

    // Fetch task by task ID
    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> TaskLifecycleException.taskAlreadyClosed("Task not found with ID: " + id));
        return mapToResponse(task);
    }

    // Fetch tasks filtered by board ID
    public List<TaskResponse> getTasksByBoard(Long boardId) {
        Board board = boardRepository.findById(boardId).orElse(null);

        return taskRepository.findByBoardIdOrderByTaskNumberAsc(boardId)
                .stream()
                .filter(t -> t.getParentId() == null) // Filter root tasks only; subtasks are linked in children
                .map(t -> mapToResponse(t, board))
                .collect(Collectors.toList());
    }

    // Update status of a task
    @Transactional
    public TaskResponse updateTaskStatus(Long id, Long taskId, String status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> TaskLifecycleException.taskAlreadyClosed("Task not found"));

        TaskStatus newStatus;
        try {
            newStatus = TaskStatus.valueOf(status);
        } catch (Exception e) {
            throw TaskLifecycleException.invalidStatusTransition(task.getStatus(), null);
        }

        lifecycleService.changeStatus(task, newStatus);

        if (task.getAssignedTo() == null) {
            throw new CustomAccessDeniedException(
                    "You are not allowed to modify this status until you assign this task"
            );
        }

        Task saved = taskRepository.save(task);
        notificationService.createNotification(
                task.getAssignedTo(),
                task.getId(),
                "Task status updated to: " + task.getStatus(),
                NotificationType.STATUS_CHANGED,
                ""
        );
        return mapToResponse(saved);
    }

    // Assign a task to an agent
    @Transactional
    public TaskResponse assignTask(Long taskId, Long assignedTo) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> TaskLifecycleException.taskAlreadyClosed("Task not found"));

        lifecycleService.assignTask(task, assignedTo);

        Task saved = taskRepository.save(task);
        notificationService.createNotification(
                assignedTo,
                task.getId(),
                "You have been assigned to task: " + task.getTitle(),
                NotificationType.TASK_ASSIGNED,
                ""
        );
        return mapToResponse(saved);
    }

    // Fetch subtasks of a parent
    public List<TaskResponse> getChildTasks(Long parentId) {
        if (!taskRepository.existsById(parentId)) {
            throw TaskLifecycleException.taskAlreadyClosed("Parent task not found");
        }
        return taskRepository.findByParentId(parentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fetch all root tasks
    public List<TaskResponse> getRootTasks() {
        return taskRepository.findByParentIdIsNull()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fetch tasks assigned to specific user ID
    public List<TaskResponse> getTasksAssignedToUser(Long userId) {
        return taskRepository.findByAssignedTo(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Mapper helper with automatic board resolution
    private TaskResponse mapToResponse(Task task) {
        Board board = task.getBoardId() != null
                ? boardRepository.findById(task.getBoardId()).orElse(null)
                : null;
        return mapToResponse(task, board);
    }

    // Maps task entity to DTO and attaches sprint/child info
    private TaskResponse mapToResponse(Task task, Board board) {
        List<Task> childTasks = taskRepository.findByParentId(task.getId());

        List<TaskResponse> childResponses = childTasks.stream()
                .map(this::mapToResponse)
                .toList();

        TaskResponse base = boardService.mapTask(task, board);
        base.setChildren(childResponses);

        // Map sprint display details if sprintId exists
        if (task.getSprintId() != null) {
            base.setSprintId(task.getSprintId());
            if (base.getSprintName() == null || base.getSprintName().isBlank()) {
                base.setSprintName("Sprint " + task.getSprintId());
            }
        }

        return base;
    }
}