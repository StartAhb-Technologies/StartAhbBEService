package startup.backend.service;

 import jakarta.transaction.Transactional;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import startup.backend.dto.*;
import startup.backend.entity.Lists;
import startup.backend.entity.Task;
import startup.backend.entity.TaskAssignees;
import startup.backend.exception.NameAlreadyExist;
import startup.backend.repository.TasksRepository;
import startup.backend.repository.UserTasksRepository;


import java.util.*;

import static startup.backend.util.MappingUtil.*;

@Service
public class TaskServiceImpl implements TaskService {

    private final TasksRepository tasksRepository;

    private final ListsService listsService;

    private final RestTemplate restTemplate;

    private final UserTasksRepository userTasksRepository;

   // private final startup.backend.feignClient.UserFeignClient userFeignClient;

    public TaskServiceImpl(TasksRepository tasksRepository, ListsService listsService, RestTemplate restTemplate, UserTasksRepository userTasksRepository) {
        this.tasksRepository = tasksRepository;
        this.listsService = listsService;
        this.restTemplate = restTemplate;
        this.userTasksRepository = userTasksRepository;
    }

    // i want to save task
    // if task plus few unknown userIDS then create task and assign for valid users and give info about invalid userIDS
    @Override
    @Transactional
    public String createTaskOrSubTask(TaskDTO taskDTO) {
        Lists list=listsService.getList(taskDTO.getListsId());
        if(tasksRepository.existsByTitle(taskDTO.getTitle()))
        {
            throw new NameAlreadyExist("Task already exist with name"+taskDTO.getTitle() +". please try with another name");
        }
        Task task = mapTaskDtoToTask(taskDTO,list); // needs to check userId exists or not and insert into join table
        Task savedTask = tasksRepository.save(task);
        return "Task is created successfully with id :"+savedTask;

//        if(taskDTO.getAssigneeIds()!=null)
//        {
//            TaskAssignResponse taskAssignResponse= assignTask(buildAssignTaskRequestDto(taskDTO.getAssigneeIds(), savedTask.getId()), token);
//            taskAssignResponse.getMessage()
//        }
//
//        // assigning users
//        if (taskDTO.getAssigneeIds() != null) {
//            List<Long> unKnownUserIds = new ArrayList<>();
//            taskDTO.getAssigneeIds().forEach(userId -> {
//             if(isUserExist(userId,token)) {
//                        assignTask(userId,savedTask.getId());
//                } else {
//                    unKnownUserIds.add(userId);
//                }
//            });
//            return TaskAssignResponse.builder().taskId(savedTask.getId()).invalidUserIds(unKnownUserIds).assignedUserIds(taskDTO.getAssigneeIds().stream().filter(id -> !unKnownUserIds.contains(id)).toList())
//                    .message(!unKnownUserIds.isEmpty() ? "Task is created successfully and Assigned to users" : "Task created successfully and assigned to valid users and few ids are invalid").build();
//        }
//        return TaskAssignResponse.builder().taskId(savedTask.getId())
//                .message("Task is created successfully").build();
    }

    // helper method to consume user Exist api from UserApp

    public UsersValidationResponse isUsersExist(List<Long> userIds,String token)
    {

      // return userFeignClient.isUsersExist(buildUsersValidationRequest(userIds),token).getBody();
        String url="http://localhost:8082/api/v1/users/is-exist";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token); // ✅ Forward token
        HttpEntity<UsersValidationRequest> entity = new HttpEntity<>(buildUsersValidationRequest(userIds),headers);


        UsersValidationResponse usersValidationResponse=restTemplate.exchange(url, HttpMethod.POST, entity, UsersValidationResponse.class).getBody();
        return usersValidationResponse;
    }

    public TaskAssignResponse assignTask(AssignTaskRequestDto assignTaskRequestDto,String token)
    {
        // need to check valid userIds or not. if yes check userIds which already assigned to that task. just assign which are not assigned till now.
        StringBuilder responseMesage=new StringBuilder();

        UsersValidationResponse usersValidationResponse=isUsersExist(assignTaskRequestDto.getUserIds(),token);

       if(!usersValidationResponse.getInvalidUserIds().isEmpty())
       {
           responseMesage.append("found few Invalid UserIds :"+usersValidationResponse.getInvalidUserIds() +" And ");
       }
       List<Long> alreadyAssignedUsers =Optional.ofNullable(usersValidationResponse.getValidUserIds())
                .orElse(Collections.emptyList())
                .stream().filter(userId->
                {
                return userTasksRepository.existsByUserIdAndTaskId(userId,assignTaskRequestDto.getTaskId()); // includes if it return true
                }).toList();
       if(!alreadyAssignedUsers.isEmpty())
       {
           responseMesage.append("task already assigned to users :"+alreadyAssignedUsers +" And ");
       }
        // for already assigned users just we are not assigning again i.e not even giving info to user that few arelready assigned

       List<Long> validUserIdsToAssign= Optional.ofNullable(usersValidationResponse.getValidUserIds())
                .orElse(Collections.emptyList())
                .stream()
                .filter(userId->!alreadyAssignedUsers.contains(userId))
                .toList();
        if(!validUserIdsToAssign.isEmpty()) {
            AssignTaskRequestDto validAssignTaskRequestDto = buildAssignTaskRequestDto(validUserIdsToAssign, assignTaskRequestDto.getTaskId());
            List<TaskAssignees> userTasks = buildUsersTaskEntity(validAssignTaskRequestDto);
            userTasksRepository.saveAll(userTasks);
            responseMesage.append("task assigned successfully to users :"+validUserIdsToAssign);
        }
        return TaskAssignResponse.builder().taskId(assignTaskRequestDto.getTaskId()).message(responseMesage.toString()).invalidUserIds(usersValidationResponse.getInvalidUserIds()).alreadyAssignedUsers(alreadyAssignedUsers).assignedUserIds(validUserIdsToAssign).build();
    }


    // helper method to assign task to one user



    @Override
    @Transactional
    public TaskDTO getTaskById(Long taskId) {
        Task task = getTask(taskId);
        return mapTaskToTaskDto(task,true);
    }

    @Override
    public Task getTask(Long taskId) {
        return tasksRepository.findById(taskId).orElseThrow(() -> new RuntimeException("No Tasks found with this id"));
    }

    @Override
    @Transactional
    public String updateTaskOrSubTask(TaskDTO taskDto, Long taskId) {

        Task task = getTask(taskId);

        Optional.ofNullable(taskDto.getTitle()).ifPresent(task::setTitle);
        Optional.ofNullable(taskDto.getDescription()).ifPresent(task::setDescription);
        Optional.ofNullable(taskDto.getStatus()).ifPresent(value->task.setStatus(Task.Status.valueOf(value)));
        Optional.ofNullable(taskDto.getPriority()).ifPresent(value->task.setPriority(Task.Priority.valueOf(value)));
        Optional.ofNullable(taskDto.getDueTime()).ifPresent(task::setDueTime);
        Optional.ofNullable(taskDto.getStartTime()).ifPresent(task::setStartTime);

        // need to add assignee to existing assign group
       // Hibernate initializes @ManyToMany associations to an empty collection by default. no null pointer here
      //  Optional.ofNullable(taskDto.getAssigneeIds()).ifPresent(value->task.getAssignees().addAll(buildUsers(value)));
// TODO : make changes to insert into joinTable

        try {
            tasksRepository.save(task);
        }catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("This Task was updated by someone else. Please reload and try again.");
        }
        return "Task "+task.getTitle() +"updated successfully";
    }

    @Override
    @Transactional
    public String deleteTaskOrSubTask(Long taskId) {
        Task task = getTask(taskId);
        tasksRepository.delete(task);
        return "Task "+task.getTitle() +"deleted successfully";
    }



}