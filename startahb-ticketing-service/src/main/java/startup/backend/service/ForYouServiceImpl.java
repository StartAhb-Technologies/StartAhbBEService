package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.client.AuthServiceClient;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.ForYouActivityResponse;
import startup.backend.dto.ForYouResponse;
import startup.backend.dto.ForYouUserResponse;
import startup.backend.dto.UserResponse;
import startup.backend.entity.Task;
import startup.backend.entity.UserTaskActivity;
import startup.backend.enums.ForYouFilter;
import startup.backend.repository.TaskRepository;
import startup.backend.repository.UserTaskActivityRepository;
import startup.backend.service.ForYouService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ForYouServiceImpl implements ForYouService {

    private final TaskRepository taskRepository;
    private final UserTaskActivityRepository userTaskActivityRepository;
    private final AuthServiceClient authServiceClient;


    // =========================================================
    // MAIN FOR YOU DASHBOARD
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public ForYouResponse getForYou(
            Long userId,
            ForYouFilter filter
    ) {

        if (filter == null) {
            filter = ForYouFilter.RECOMMENDED;
        }

        List<Task> tasks;

        switch (filter) {

            case ASSIGNED_TO_ME:
                tasks = taskRepository.findByAssignedTo(userId);
                break;

            case STARRED:
                tasks = getStarredTasks(userId);
                break;

            case VIEWED:
                tasks = getViewedTasks(userId);
                break;

            case WORKED_ON:
                tasks = getWorkedOnTasks(userId);
                break;

            case MY_AGENT_SESSIONS:

                /*
                 * There is currently no AgentSession entity
                 * in the provided backend.
                 *
                 * For now we use tasks assigned to the user.
                 *
                 * This can be replaced later when the actual
                 * AgentSession backend is available.
                 */

                tasks = taskRepository.findByAssignedTo(userId);
                break;

            case RECOMMENDED:
            default:
                tasks = getRecommendedTasks(userId);
                break;
        }


        List<ForYouActivityResponse> activities =
                tasks.stream()
                        .sorted(
                                Comparator.comparing(
                                        this::getActivityDate,
                                        Comparator.nullsLast(
                                                Comparator.reverseOrder()
                                        )
                                )
                        )
                        .map(task -> mapActivity(task, userId))
                        .collect(Collectors.toList());


        LocalDateTime oneMonthAgo =
                LocalDateTime.now().minusMonths(1);


        List<ForYouActivityResponse> recentActivities =
                activities.stream()
                        .filter(activity ->
                                getActivityDate(activity)
                                        .isAfter(oneMonthAgo)
                        )
                        .collect(Collectors.toList());


        List<ForYouActivityResponse> olderActivities =
                activities.stream()
                        .filter(activity ->
                                !getActivityDate(activity)
                                        .isAfter(oneMonthAgo)
                        )
                        .collect(Collectors.toList());


        int assignedCount =
                taskRepository.findByAssignedTo(userId).size();


        return ForYouResponse.builder()
                .activities(recentActivities)
                .olderActivities(olderActivities)
                .assignedToMeCount(assignedCount)
                .selectedFilter(filter.name())
                .build();
    }


    // =========================================================
    // RECOMMENDED
    // =========================================================

    private List<Task> getRecommendedTasks(Long userId) {

        List<Task> assigned =
                taskRepository.findByAssignedTo(userId);

        List<Task> created =
                taskRepository.findAll()
                        .stream()
                        .filter(task ->
                                Objects.equals(
                                        task.getCreatedBy(),
                                        userId
                                )
                        )
                        .toList();


        Map<Long, Task> uniqueTasks =
                new LinkedHashMap<>();

        assigned.forEach(
                task -> uniqueTasks.put(task.getId(), task)
        );

        created.forEach(
                task -> uniqueTasks.put(task.getId(), task)
        );


        return new ArrayList<>(uniqueTasks.values());
    }


    // =========================================================
    // STARRED
    // =========================================================

    private List<Task> getStarredTasks(Long userId) {

        List<UserTaskActivity> activities =
                userTaskActivityRepository
                        .findByUserIdAndStarredTrueOrderByUpdatedAtDesc(
                                userId
                        );


        return activities.stream()
                .map(activity ->
                        taskRepository.findById(activity.getTaskId())
                                .orElse(null)
                )
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    // =========================================================
    // VIEWED
    // =========================================================

    private List<Task> getViewedTasks(Long userId) {

        List<UserTaskActivity> activities =
                userTaskActivityRepository
                        .findByUserIdAndViewedTrueOrderByLastViewedAtDesc(
                                userId
                        );


        return activities.stream()
                .map(activity ->
                        taskRepository.findById(activity.getTaskId())
                                .orElse(null)
                )
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    // =========================================================
    // WORKED ON
    // =========================================================

    private List<Task> getWorkedOnTasks(Long userId) {

        List<UserTaskActivity> activities =
                userTaskActivityRepository
                        .findByUserIdAndLastWorkedAtIsNotNullOrderByLastWorkedAtDesc(
                                userId
                        );


        return activities.stream()
                .map(activity ->
                        taskRepository.findById(activity.getTaskId())
                                .orElse(null)
                )
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    // =========================================================
    // MARK TASK AS VIEWED
    // =========================================================

    @Override
    public void markTaskViewed(
            Long userId,
            Long taskId
    ) {

        UserTaskActivity activity =
                getOrCreateActivity(userId, taskId);


        LocalDateTime now =
                LocalDateTime.now();


        activity.setViewed(true);


        if (activity.getFirstViewedAt() == null) {
            activity.setFirstViewedAt(now);
        }


        activity.setLastViewedAt(now);

        userTaskActivityRepository.save(activity);
    }


    // =========================================================
    // STAR / UNSTAR
    // =========================================================

    @Override
    public void updateStarred(
            Long userId,
            Long taskId,
            boolean starred
    ) {

        UserTaskActivity activity =
                getOrCreateActivity(userId, taskId);


        activity.setStarred(starred);

        userTaskActivityRepository.save(activity);
    }


    // =========================================================
    // MARK TASK AS WORKED ON
    // =========================================================

    @Override
    public void markTaskWorkedOn(
            Long userId,
            Long taskId
    ) {

        UserTaskActivity activity =
                getOrCreateActivity(userId, taskId);


        activity.setLastWorkedAt(
                LocalDateTime.now()
        );


        userTaskActivityRepository.save(activity);
    }


    // =========================================================
    // CREATE / GET USER TASK ACTIVITY
    // =========================================================

    private UserTaskActivity getOrCreateActivity(
            Long userId,
            Long taskId
    ) {

        return userTaskActivityRepository
                .findByUserIdAndTaskId(userId, taskId)
                .orElseGet(() -> {

                    if (!taskRepository.existsById(taskId)) {

                        throw new RuntimeException(
                                "Task not found with ID: " + taskId
                        );
                    }


                    return UserTaskActivity.builder()
                            .userId(userId)
                            .taskId(taskId)
                            .starred(false)
                            .viewed(false)
                            .build();
                });
    }


    // =========================================================
    // MAP TASK → FOR YOU ACTIVITY
    // =========================================================

    private ForYouActivityResponse mapActivity(
            Task task,
            Long currentUserId
    ) {

        UserTaskActivity activity =
                userTaskActivityRepository
                        .findByUserIdAndTaskId(
                                currentUserId,
                                task.getId()
                        )
                        .orElse(null);


        List<ForYouUserResponse> users =
                new ArrayList<>();


        // Add task creator
        if (task.getCreatedBy() != null) {

            ForYouUserResponse creator =
                    getUser(task.getCreatedBy());

            if (creator != null) {
                users.add(creator);
            }
        }


        // Add assigned user
        if (task.getAssignedTo() != null
                && !Objects.equals(
                task.getAssignedTo(),
                task.getCreatedBy()
        )) {

            ForYouUserResponse assignee =
                    getUser(task.getAssignedTo());

            if (assignee != null) {
                users.add(assignee);
            }
        }


        LocalDateTime date =
                getActivityDate(task);


        return ForYouActivityResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
//                .type(getDisplayType(task))
                .taskType(task.getType())
                .key(generateTaskKey(task))
                .space("StartupCRM")
                .users(users)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .date(formatRelativeDate(date))
                .starred(
                        activity != null
                                && activity.isStarred()
                )
                .viewed(
                        activity != null
                                && activity.isViewed()
                )
                .build();
    }


    // =========================================================
    // GET USER
    // =========================================================

    private ForYouUserResponse getUser(Long userId) {

        try {

            ApiResponse<UserResponse> response =
                    authServiceClient.getUserById(userId);


            if (response == null
                    || response.getData() == null) {

                return null;
            }


            UserResponse user =
                    response.getData();


            String firstName =
                    safe(user.getFirstName());

            String lastName =
                    safe(user.getLastName());


            String fullName =
                    (firstName + " " + lastName)
                            .trim();


            String initials =
                    getInitials(
                            firstName,
                            lastName
                    );


            return ForYouUserResponse.builder()
                    .id(user.getId())
                    .firstName(firstName)
                    .lastName(lastName)
                    .fullName(fullName)
                    .initials(initials)
                    //.profileImage(user.getProfileImage())
                    .build();

        } catch (Exception e) {

            return null;
        }
    }


    // =========================================================
    // DISPLAY TYPE
    // =========================================================
//
//    private String getDisplayType(Task task) {
//
//        if (task.getType() == null) {
//            return "Task";
//        }
//
//
//        return switch (task.getType()) {
//
//            case TICKET -> "Ticket";
//
//            case SUBTASK -> "Subtask";
//
//            case PERSONAL -> "Personal";
//        };
//    }


    // =========================================================
    // TASK KEY
    // =========================================================

    private String generateTaskKey(Task task) {

        return "INA-" + task.getId();
    }


    // =========================================================
    // ACTIVITY DATE
    // =========================================================

    private LocalDateTime getActivityDate(Task task) {

        if (task.getUpdatedAt() != null) {
            return task.getUpdatedAt();
        }

        return task.getCreatedAt();
    }


    private LocalDateTime getActivityDate(
            ForYouActivityResponse activity
    ) {

        if (activity.getUpdatedAt() != null) {
            return activity.getUpdatedAt();
        }

        return activity.getCreatedAt();
    }


    // =========================================================
    // RELATIVE DATE
    // =========================================================

    private String formatRelativeDate(
            LocalDateTime date
    ) {

        if (date == null) {
            return "";
        }


        Duration duration =
                Duration.between(
                        date,
                        LocalDateTime.now()
                );


        long minutes =
                duration.toMinutes();

        long hours =
                duration.toHours();

        long days =
                duration.toDays();


        if (minutes < 1) {
            return "Just now";
        }

        if (minutes < 60) {
            return minutes + "m ago";
        }

        if (hours < 24) {
            return hours + "h ago";
        }

        if (days == 1) {
            return "Yesterday";
        }

        if (days < 30) {
            return days + "d ago";
        }

        return date.toLocalDate().toString();
    }


    // =========================================================
    // STRING HELPERS
    // =========================================================

    private String safe(String value) {

        return value == null
                ? ""
                : value;
    }


    private String getInitials(
            String firstName,
            String lastName
    ) {

        StringBuilder initials =
                new StringBuilder();


        if (firstName != null
                && !firstName.isBlank()) {

            initials.append(
                    firstName
                            .trim()
                            .charAt(0)
            );
        }


        if (lastName != null
                && !lastName.isBlank()) {

            initials.append(
                    lastName
                            .trim()
                            .charAt(0)
            );
        }


        if (initials.isEmpty()) {
            return "?";
        }


        return initials
                .toString()
                .toUpperCase();
    }
}