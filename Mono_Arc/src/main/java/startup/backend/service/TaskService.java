package startup.backend.service;

import startup.backend.dto.TaskAssignResponse;
import startup.backend.dto.TaskDTO;
import startup.backend.entity.Task;

public interface TaskService {
    String createTaskOrSubTask(TaskDTO taskDTO);
     TaskDTO getTaskById(Long taskId);

     // helper method
      Task getTask(Long taskId);

    String updateTaskOrSubTask(TaskDTO taskDto, Long taskId);

    String deleteTaskOrSubTask(Long taskId);
 }
