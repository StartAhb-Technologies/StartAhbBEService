package startup.backend.service;

import startup.backend.dto.SpaceDTO;
import startup.backend.dto.WorkspaceDTO;
import startup.backend.entity.Space;
import startup.backend.entity.WorkSpace;

import java.util.List;

public interface WorkSpaceService {

    String createWorkSpace(WorkspaceDTO workspaceDTO);
    WorkspaceDTO getWorkSpaceById(Long workSpaceId);
    List<WorkspaceDTO> getAllWorkSpacesOfUser(Long userId);

    WorkSpace getWorkSpace(Long workSpaceId);

    List<SpaceDTO> getAllSpacesOfWorkSpace(Long workSpaceId);

    String updateWorkSpace(WorkspaceDTO workspaceDTO,Long workSpaceId);
    String deleteWorkSpace(Long workSpaceId);

    // Space Operations
}
