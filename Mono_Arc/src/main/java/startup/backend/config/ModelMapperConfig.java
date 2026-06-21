package startup.backend.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import startup.backend.dto.ListDTO;
import startup.backend.dto.SpaceDTO;
import startup.backend.dto.TaskDTO;
import startup.backend.dto.WorkspaceDTO;
import startup.backend.entity.Lists;
import startup.backend.entity.Space;
import startup.backend.entity.Task;
import startup.backend.entity.WorkSpace;

@Configuration
public class ModelMapperConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ModelMapper modelMapper() {

        ModelMapper modelMapper = new ModelMapper();
//
//        // Task → TaskDto
//        modelMapper.createTypeMap(Task.class, TaskDTO.class)
//                .addMapping(Task::getSubtasks,TaskDTO::setSubTaskDtos);
//
//        // ListEntity → ListDto
//        modelMapper.typeMap(Lists.class, ListDTO.class)
//                .addMapping(Lists::getTasks, ListDTO::setTaskDTOs);
//
//        // Space → SpaceDto
//        modelMapper.typeMap(Space.class, SpaceDTO.class)
//                .addMapping(Space::getLists, SpaceDTO::setListsDtos);
//
//        // Workspace → WorkspaceDto
//        modelMapper.typeMap(WorkSpace.class, WorkspaceDTO.class)
//                .addMapping(WorkSpace::getSpaces, WorkspaceDTO::setSpaceDTOs);

        return modelMapper;
    }
}
