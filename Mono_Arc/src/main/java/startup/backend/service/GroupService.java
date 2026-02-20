package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.provisioning.GroupManager;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import startup.backend.dto.GroupDto;
import startup.backend.dto.GroupResponseDto;
import startup.backend.dto.UsersValidationRequest;
import startup.backend.dto.UsersValidationResponse;
import startup.backend.entity.ChatGroup;
import startup.backend.entity.GroupMembers;
import startup.backend.repository.ChatGroupRepository;
import startup.backend.repository.GroupMembersRepository;


import jakarta.transaction.Transactional;

import java.util.*;

import static startup.backend.util.MappingUtil.buildUsersValidationRequest;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final ChatGroupRepository chatGroupRepository;

    private final RestTemplate restTemplate;

    private final GroupMembersRepository groupMembersRepository;

    // Create a Group
    @Transactional
    public GroupResponseDto createGroup(GroupDto groupDto,String token) {
//        User creator = userRepository.findById(groupDto.getCreatedBy())
//                .orElseThrow(() -> new RuntimeException("User not found"));

        //If creatorId is invalid, reject the request entirel
        //Proceed to create group with valid users only:

        if(!isUserExist(groupDto.getCreatedBy(),token))
        {
            throw new RuntimeException("User not found");
        }
        ChatGroup group = new ChatGroup();
        group.setGroupName(groupDto.getGroupName());
        group.setCreatedBy(groupDto.getCreatedBy());
        ChatGroup savedGroup = chatGroupRepository.save(group);

        UsersValidationResponse usersValidationResponse =isUsersExist(groupDto.getMembers(),token);


        // group members info if provided
        Optional<List<GroupMembers>> groupMembers= Optional.ofNullable(usersValidationResponse.getValidUserIds())
                .map(validIds->{
                    return buildGroupMembersEntities(savedGroup.getId(),validIds);
                });
        groupMembers.ifPresent(groupMembersRepository::saveAll);


        Optional<List<Long>> invalidUserIds=Optional.ofNullable(usersValidationResponse.getInvalidUserIds()).filter(userIds->!userIds.isEmpty());

//        group.setMembers(new HashSet<>(userRepository.findAllById(groupDto.getMembers())));

        //
        return GroupResponseDto.builder()
                .groupId(savedGroup.getId())
                .groupName(savedGroup.getGroupName())
                .createdBy(savedGroup.getCreatedBy())
                .validUserIds(usersValidationResponse.getValidUserIds())
                .invalidUserIds(invalidUserIds.orElse(null)).build();

    }

    private List<GroupMembers> buildGroupMembersEntities(Long groupId, List<Long> userIds) {
        return userIds.stream().map(userId ->
                buildGroupMemberEntity(groupId, userId)).toList();
    }

    private GroupMembers buildGroupMemberEntity(Long groupId, Long userId) {

        return GroupMembers.builder().groupId(groupId).userId(userId).build();
    }



    public Boolean isUserExist(Long userId, String token)
    {
        String url="http://localhost:8082/api/v1/users/is-exist?userId={actualUserId}";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token); // ✅ Forward token
        HttpEntity entity = new HttpEntity<>(headers);

        Map<String,Long> uriParams=new HashMap();
        uriParams.put("actualUserId",userId);

        return restTemplate.exchange(url, HttpMethod.GET, entity,Boolean.class,uriParams).getBody();

    }
    public UsersValidationResponse isUsersExist(List<Long> userIds,String token)
    {

        // return userFeignClient.isUsersExist(buildUsersValidationRequest(userIds),token).getBody();
        String url="http://localhost:8082/api/v1/users/is-exist";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token); // ✅ Forward token
        HttpEntity<UsersValidationRequest> entity = new HttpEntity<>(buildUsersValidationRequest(userIds),headers);


        UsersValidationResponse usersValidationResponse=restTemplate.exchange(url, HttpMethod.POST, entity, UsersValidationResponse.class).getBody();
        return usersValidationResponse;
    }

    // Add User to Group
    @Transactional
    public String addUserToGroup(Long groupId, Long userId,String token) {
        ChatGroup group = chatGroupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!isUserExist(userId,token))
        {
            throw new RuntimeException("User not found");
        }
        //TODO need to check if that user is already memeber in group

        Optional<GroupMembers> groupMember=groupMembersRepository.findByGroupIdAndUserId(groupId,userId);


        groupMember.ifPresent(member->
                {
                    throw new RuntimeException("User is already a group member ");
                });

        groupMembersRepository.save(buildGroupMemberEntity(groupId,userId));

        return "User added successfully to group with ID: " + groupId;
    }


    // Remove User from Group
    @Transactional
    public String removeUserFromGroup(Long groupId, Long userId,String token) {
        // Fetch the group and user entities
        ChatGroup group = chatGroupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!isUserExist(userId,token))
        {
            throw new RuntimeException("User not found");
        }

         GroupMembers groupMember=groupMembersRepository.findByGroupIdAndUserId(groupId,userId).orElseThrow(()->new RuntimeException("User is not a member of the group"));

        // Validate if the user exists in the group's members
//        if (!group.getMembers().contains(user)) {
//            throw new RuntimeException("User is not a member of the group");
//        }

        groupMembersRepository.delete(groupMember);

        return "User removed successfully from group with ID: " + groupId;
    }


}
