package startup.backend.service;

import startup.backend.dto.SpaceDTO;
import startup.backend.entity.Space;

import java.util.List;

public interface SpaceService {

    String createSpace(SpaceDTO spaceDto);
    SpaceDTO getSpaceById(Long id);
    Space getSpace(Long spaceId) ;


    String updateSpace(SpaceDTO spaceDTO,Long spaceId);

    String deleteSpace(Long spaceId);

    // List<SpaceDTO> getAllSpacesOfWorkSpace(Long workSpaceId);
}
