package startup.backend.controller;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.ListDTO;
import startup.backend.dto.SpaceDTO;
import startup.backend.dto.TaskDTO;
import startup.backend.service.ListsServiceImpl;

import java.util.List;

@RestController
@RequestMapping(path="/lists")
public class ListsController {

    private final ListsServiceImpl listsServiceImpl;

    public ListsController(ListsServiceImpl listsServiceImpl) {
        this.listsServiceImpl = listsServiceImpl;
    }

    @PostMapping(path = "")
    public ResponseEntity<String> createLists(@RequestBody @Valid ListDTO listDTO) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(listsServiceImpl.createList(listDTO));
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<ListDTO> getListsById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(listsServiceImpl.getListById(id));
    }


    // we get only all tasks of list id not its subtasks

    @GetMapping(path = "{listId}/tasks")
    public ResponseEntity<List<TaskDTO>> getAllTaskOfList(@PathVariable("listId") Long listId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(listsServiceImpl.getAllTasksOfList(listId));
    }


    // TODO UPDATE AND DELETE
    @PutMapping(path = "/{id}")
    public ResponseEntity<String> updateLists(@RequestBody ListDTO listDTO, @PathVariable("id") Long listsId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(listsServiceImpl.updateList(listDTO, listsId));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteLists(@PathVariable("id") Long listsId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(listsServiceImpl.deleteList(listsId));
    }
}
