package startup.backend.service;

import startup.backend.dto.ListDTO;
import startup.backend.dto.TaskDTO;
import startup.backend.entity.Lists;

import java.util.List;

public interface ListsService {

    String createList(ListDTO listDTO);
    ListDTO getListById(Long listsId);

    // helper
    Lists getList(Long listId);

    List<TaskDTO> getAllTasksOfList(Long listsId);

    // update and delete'

    String updateList(ListDTO listDTO,Long listId);

    String deleteList(Long listId);




}
