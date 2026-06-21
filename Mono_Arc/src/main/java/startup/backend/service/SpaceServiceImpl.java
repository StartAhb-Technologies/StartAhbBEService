package startup.backend.service;
import jakarta.transaction.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import startup.backend.dto.ListDTO;
import startup.backend.dto.SpaceDTO;
import startup.backend.entity.Space;
import startup.backend.entity.WorkSpace;
import startup.backend.exception.NameAlreadyExist;
import startup.backend.repository.SpaceRepository;


import java.util.List;
import java.util.Optional;

import static startup.backend.util.MappingUtil.*;

@Service
public class SpaceServiceImpl  implements  SpaceService{

    private final SpaceRepository spaceRepository;

    private final WorkSpaceService  workSpaceService;

    public SpaceServiceImpl(SpaceRepository spaceRepository, WorkSpaceService workSpaceService) {
        this.spaceRepository = spaceRepository;
        this.workSpaceService = workSpaceService;
     }

    @Override
    @Transactional
    public String createSpace(SpaceDTO spaceDto) {

        WorkSpace workSpace =workSpaceService.getWorkSpace(spaceDto.getWorkspaceId());

        if(spaceRepository.existsByName(spaceDto.getName()))
        {
            throw new NameAlreadyExist("Space already exist with name"+spaceDto.getName() +". please try with another name");
        }
        Space space=mapSpaceDtoToSpace(spaceDto,workSpace);
        Space savedSpace=spaceRepository.save(space);
        return "Space "+savedSpace.getName()+" created successfully";
    }


    @Override
    @Transactional // for loading lists when space.getLists();
    public SpaceDTO getSpaceById(Long id) {
        Space space=getSpace(id);
        return mapSpaceToSpaceDto(space,true,true,false);
    }


    public List<ListDTO> getAllListsOfSpace(Long spaceId) {

        Space space=getSpace(spaceId);

        if(space.getLists()!=null && !space.getLists().isEmpty())
        {
            return mapListsToListDtos(space.getLists(),false,false);
        }
        else
        {
            throw new RuntimeException("No Lists for this space id "+spaceId);
        }
    }

    // helper method

    @Override
    public Space getSpace(Long spaceId) {
       return spaceRepository.findById(spaceId).orElseThrow(()->new RuntimeException("Space Not Found with this id "+ spaceId));
    }



    @Override
    @Transactional
    public String updateSpace(SpaceDTO spaceDTO, Long spaceId) {
        Space space = getSpace(spaceId);
        Optional.ofNullable(spaceDTO.getName()).ifPresent(space::setName);
        Optional.ofNullable(spaceDTO.getDescription()).ifPresent(space::setDescription);
        try {
            Space savedSpace = spaceRepository.save(space);
        }catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("This Space was updated by someone else. Please reload and try again.");
        }
        return "Space "+spaceDTO.getName() +" updated successfully";
    }

    @Override
    @Transactional
    public String deleteSpace(Long spaceId) {
        Space space = getSpace(spaceId);
       try {
           spaceRepository.delete(space);
       }
        catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("Something went wrong. Please reload and try again.");
        }
        return "Space "+space.getName()+" deleted successfully";
    }


}
