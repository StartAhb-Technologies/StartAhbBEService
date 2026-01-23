package startup.backend.controller;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.ListDTO;
import startup.backend.dto.SpaceDTO;
import startup.backend.dto.WorkspaceDTO;
import startup.backend.service.SpaceServiceImpl;

import java.util.List;


@RestController
@RequestMapping("/spaces")
public class SpaceController {

    //TODO NEED to handle PK

    private final SpaceServiceImpl spaceServiceImpl;

    public SpaceController(SpaceServiceImpl spaceServiceImpl) {
        this.spaceServiceImpl = spaceServiceImpl;
    }


    @PostMapping(path = "")
    public ResponseEntity<String> createSpace(@RequestBody @Valid SpaceDTO spaceDto) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(spaceServiceImpl.createSpace(spaceDto));
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<SpaceDTO> getSpaceById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(spaceServiceImpl.getSpaceById(id));
    }

    //Get all Lists (for space)

    @GetMapping(path = "{spaceId}/lists")
    public ResponseEntity<List<ListDTO>> getAllListsOfSpace(@PathVariable("spaceId") Long spaceId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(spaceServiceImpl.getAllListsOfSpace(spaceId));
    }


    // need to be in workpace controller
    //Get all Spaces (for Workspace)

//    @GetMapping(path = "/workspaces/{workspaceId}/spaces")
//    public ResponseEntity<List<SpaceDTO>> getSpacesByWorkspaceId(@PathVariable("workspaceId") Long workspaceId) {
//        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(spaceServiceImpl.getAllSpacesOfWorkSpace(workspaceId));
//        // TODO need to handle when no workspaces with a message
//    }

    // TODO UPDATE AND DELETE

    @PutMapping(path="/{id}")
    public ResponseEntity<String> updateSpace(@RequestBody SpaceDTO spaceDTO, @PathVariable("id") Long spaceId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(spaceServiceImpl.updateSpace(spaceDTO,spaceId));
    }

    @DeleteMapping(path="/{id}")
    public ResponseEntity<String> deleteSpace(@PathVariable("id") Long spaceId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(spaceServiceImpl.deleteSpace(spaceId));
    }


}
