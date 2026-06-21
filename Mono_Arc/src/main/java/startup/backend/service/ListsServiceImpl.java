package startup.backend.service;

import jakarta.transaction.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import startup.backend.dto.ListDTO;
import startup.backend.dto.TaskDTO;
import startup.backend.entity.Lists;
import startup.backend.entity.Space;
import startup.backend.exception.NameAlreadyExist;
import startup.backend.repository.ListsRepository;


import java.util.List;
import java.util.Optional;

import static startup.backend.util.MappingUtil.*;

@Service
public class ListsServiceImpl implements ListsService{

    private final ListsRepository listsRepository;

    private final SpaceService spaceService;

    public ListsServiceImpl(ListsRepository listsRepository, SpaceService spaceService) {
        this.listsRepository = listsRepository;
        this.spaceService = spaceService;
    }


    @Override
    @Transactional
    public String createList(ListDTO listDTO) {

        Space space=spaceService.getSpace(listDTO.getSpaceId());

        if(listsRepository.existsByName(listDTO.getName()))
        {
            throw new NameAlreadyExist("Lists already exist with name"+listDTO.getName() +". please try with another name");
        }
        Lists lists=mapListsDtoToLists(listDTO,space);
        Lists savedLists=listsRepository.save(lists);
        return "Lists "+savedLists.getName()+" created successfully";
    }

    @Override
    @Transactional
    public ListDTO getListById(Long listsId) {
        Lists lists=getList(listsId);
        return mapListToListDto(lists,true,false);
    }



    @Override
    @Transactional
    public List<TaskDTO> getAllTasksOfList(Long listsId) {

        Lists lists=getList(listsId);

        if(lists.getTasks()!=null && !lists.getTasks().isEmpty())
        {
            return mapTaskListToTaskDtoList(lists.getTasks(),false);
         }
        else {
            throw new RuntimeException("No Tasks found for this list "+listsId);
        }
    }
    @Override
    public Lists getList(Long listId) {

        return listsRepository.findById(listId).orElseThrow(()->new RuntimeException("no Lists for this Id"));

    }



    @Override
    @Transactional
    public String updateList(ListDTO listDTO, Long listId) {

        Lists list=getList(listId);
        Optional.ofNullable(listDTO.getName()).ifPresent(list::setName);
        Optional.ofNullable(listDTO.getPosition()).ifPresent(list::setPosition);
        try {
            listsRepository.save(list);
        }catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("This List was updated by someone else. Please reload and try again.");
        }

        return "List "+listDTO.getName()+"Updated successfully";
    }

    @Override
    @Transactional
    public String deleteList(Long listId) {
        Lists list=getList(listId);
        try {
            listsRepository.delete(list);
        }catch (ObjectOptimisticLockingFailureException ex) {  // for concurrency
            throw new RuntimeException("Something went wrong. Please reload and try again.");
        }
        return "List "+list.getName() +"deleted successfully";
    }
}
