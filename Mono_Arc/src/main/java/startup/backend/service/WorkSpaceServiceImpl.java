package startup.backend.service;
 import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import startup.backend.dto.SpaceDTO;
import startup.backend.dto.WorkspaceDTO;
import startup.backend.entity.WorkSpace;
import startup.backend.exception.NameAlreadyExist;
import startup.backend.repository.WorkSpaceRepository;
import java.util.List;
 import java.util.Optional;

import static startup.backend.util.MappingUtil.*;

@Service
public class WorkSpaceServiceImpl implements  WorkSpaceService{

    private final WorkSpaceRepository workSpaceRepository;

    @Autowired
    public WorkSpaceServiceImpl(WorkSpaceRepository workSpaceRepository) {
        this.workSpaceRepository = workSpaceRepository;
    }

    @Override
    @Transactional
    public String createWorkSpace(WorkspaceDTO workspaceDTO) {
        // check is workspace is already there with same in db.
        if(workSpaceRepository.existsByName(workspaceDTO.getName())) // handling at APP layer. can also handle at db by taking as unique and catch data integrity exception globally
        {
            throw new NameAlreadyExist("work space with name "+ workspaceDTO.getName()+ "already exist.please try with another name");
        }
        WorkSpace workSpace=mapWorkSpaceDtoToWorkSpace(workspaceDTO);

        WorkSpace savedWorkSpace=workSpaceRepository.save(workSpace);
        return savedWorkSpace.getName()+" work Space created successfully";
    }

    @Override
    @Transactional // to make sure that all its spaces loaded when workspace.getspaces() with in same transaction
    public WorkspaceDTO getWorkSpaceById(Long workSpaceId) {
        WorkSpace  workSpace=getWorkSpace(workSpaceId);
        return mapWorkSpaceToWorkSpaceDto(workSpace,true,true,true,false);
    }

    @Override
    @Transactional
    public List<WorkspaceDTO> getAllWorkSpacesOfUser(Long userId) {

        List<WorkSpace> workSpaceList=workSpaceRepository.findByOwnerId(userId).orElseThrow(()->new RuntimeException("No workspaces found ")); // user.id

       return workSpaceList.stream().map(workSpace->mapWorkSpaceToWorkSpaceDto(workSpace,false,false,false,false)).toList();
    }

    @Override
    @Transactional
    public List<SpaceDTO> getAllSpacesOfWorkSpace(Long workSpaceId) {
        WorkSpace  workSpace=getWorkSpace(workSpaceId);
        if(workSpace.getSpaces()!=null && !workSpace.getSpaces().isEmpty())
        {
            return mapSpaceListToSpaceDtoList(workSpace.getSpaces(),false,false,false);
        }
        else
        {
            throw new RuntimeException("No spaces found for this workspace id "+workSpaceId);
        }
    }

    @Override
    @Transactional
    public String updateWorkSpace(WorkspaceDTO workspaceDTO,Long workSpaceId) {

        WorkSpace  workSpace=getWorkSpace(workSpaceId);

        Optional.ofNullable(workspaceDTO.getName()).ifPresent(workSpace::setName);
        Optional.ofNullable(workspaceDTO.getDescription()).ifPresent(workSpace::setDescription);
        try {
           WorkSpace savedWorkSpace = workSpaceRepository.save(workSpace);
        }catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("This Workspace was updated by someone else. Please reload and try again.");
        }
        return "WorkSpace "+workSpace.getName() +"updated successfully";
    }

    @Override
    @Transactional
    // while deleting workspace need to delete all its associated / refered spaces,lists and tasks ,subtask
     // in mapping just cascade to delete all its associate things

    public String deleteWorkSpace(Long workSpaceId) {

        WorkSpace  workSpace=getWorkSpace(workSpaceId);
        try {
            workSpaceRepository.delete(workSpace);  // it will consider version and id. if version conflict it throws exception
                                                    // if id does not match(some one may deleted it after read), then also throws exception
        }catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("something went wrong. Please reload and try again.");
        }
//        if(rowsEffected==0)
//        {
//            // someone may updates it before this update and after this read. version conflicts may raise
//            // or someone may delete it before this update and after this read. as id could not match so delete i happen
//            // may return handled here both differently. by checking here same id exist now in db or not
//            // if exist then it is updated by someone. if not it is deleted by someone
//
//            throw new RuntimeException("Something went wrong. pls try again");
//        }
        return "WorkSpace "+workSpace.getName()+" deleted successfully";
    }


    // Helper method

    @Override
    public WorkSpace getWorkSpace(Long workSpaceId) {
        return workSpaceRepository.findById(workSpaceId).orElseThrow(() -> new RuntimeException("work space not found with this id " + workSpaceId));
    }
}
