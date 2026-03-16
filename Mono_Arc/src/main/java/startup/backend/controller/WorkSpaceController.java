package startup.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.SpaceDTO;
import startup.backend.dto.WorkspaceDTO;
import startup.backend.service.WorkSpaceServiceImpl;
import startup.backend.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/workspaces")
public class WorkSpaceController {

  private final   WorkSpaceServiceImpl  workSpaceServiceImpl;

   private final JwtTokenUtil jwtTokenUtil;

    public WorkSpaceController(WorkSpaceServiceImpl workSpaceServiceImpl, JwtTokenUtil jwtTokenUtil) {
        this.workSpaceServiceImpl = workSpaceServiceImpl;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping(path="")
    public ResponseEntity<String> createWorkSpace(@RequestBody @Valid WorkspaceDTO workspaceDTO) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(workSpaceServiceImpl.createWorkSpace(workspaceDTO));
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<WorkspaceDTO> getWorkSpaceById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(workSpaceServiceImpl.getWorkSpaceById(id));
    }
    //getAllWorkSpacesOfUser

    @GetMapping(path = "")
    public ResponseEntity<List<WorkspaceDTO>> getWorkSpacesOfUser(HttpServletRequest httpServletRequest) {
        Long userId = jwtTokenUtil.getUserIdFromRequest(httpServletRequest);
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(workSpaceServiceImpl.getAllWorkSpacesOfUser(userId));
    }

    //Get all Spaces (for Workspace)

    @GetMapping(path = "{workspaceId}/spaces")
    public ResponseEntity<List<SpaceDTO>> getSpacesByWorkspaceId(@PathVariable("workspaceId") Long workspaceId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(workSpaceServiceImpl.getAllSpacesOfWorkSpace(workspaceId));
     }

     // TODO UPDATE AND DELETE

    @PutMapping(path="/{id}")
    public ResponseEntity<String> updateWorkSpace(@RequestBody WorkspaceDTO workspaceDTO,@PathVariable("id") Long workSpaceId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(workSpaceServiceImpl.updateWorkSpace(workspaceDTO,workSpaceId));
    }

    @DeleteMapping(path="/{id}")
    public ResponseEntity<String> deleteWorkSpace(@PathVariable("id") Long workSpaceId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(workSpaceServiceImpl.deleteWorkSpace(workSpaceId));
    }

}
