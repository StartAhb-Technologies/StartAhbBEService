package startup.backend.controller;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.AssignTaskRequestDto;
import startup.backend.dto.TaskAssignResponse;
import startup.backend.dto.TaskDTO;
import startup.backend.service.TaskServiceImpl;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskServiceImpl taskServiceImpl;

    public TaskController(TaskServiceImpl taskServiceImpl) {
        this.taskServiceImpl = taskServiceImpl;
    }

    @PostMapping("")
    public ResponseEntity<String> createTask(@RequestBody @Valid TaskDTO taskDTO) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(taskServiceImpl.createTaskOrSubTask(taskDTO));
    }

    @GetMapping(path = "/{taskId}")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable("taskId") Long taskId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(taskServiceImpl.getTaskById(taskId));
    }


     // TODO : UPDATE AND DELETE
    // TODO : ADD SUBTASK UPDATE DELETE SUBTASK

    @PutMapping(path = "/{id}")
    public ResponseEntity<String> updateTaskOrSubTask(@RequestBody TaskDTO taskDTO, @PathVariable("id") Long taskId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(taskServiceImpl.updateTaskOrSubTask(taskDTO, taskId));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteTaskOrSubTask(@PathVariable("id") Long listsId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(taskServiceImpl.deleteTaskOrSubTask(listsId));
    }


    // extra endpoint
    // expose get all tasks of userId and consume in user app for getAllTasksOfUser


    @PostMapping("assign/task")
    public ResponseEntity<TaskAssignResponse> assignTasks(@RequestBody AssignTaskRequestDto assignTaskRequestDto,@RequestHeader("Authorization") String token) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(taskServiceImpl.assignTask(assignTaskRequestDto,token));
    }



}
