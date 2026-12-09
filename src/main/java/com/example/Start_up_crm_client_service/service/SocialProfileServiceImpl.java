package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.HobbiesRequest;
import com.example.Start_up_crm_client_service.dto.HobbiesResponse;
import com.example.Start_up_crm_client_service.dto.SocialProfileRequest;
import com.example.Start_up_crm_client_service.dto.SocialProfileResponse;
import com.example.Start_up_crm_client_service.entity.Hobbies;
import com.example.Start_up_crm_client_service.entity.SocialProfile;
import com.example.Start_up_crm_client_service.repository.HobbiesRepository;
import com.example.Start_up_crm_client_service.repository.SocialProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SocialProfileServiceImpl implements SocialProfileService {

    private final SocialProfileRepository repository;
    private final HobbiesRepository hobbyrepo;

    public SocialProfileResponse addAbout(SocialProfileRequest request){
        SocialProfile socialProfile = new SocialProfile();
        socialProfile.setUserId(request.getUserId());
        socialProfile.setAbout(request.getAbout());
        SocialProfile create = repository.save(socialProfile);
        return converttoResponse(create);
    }
    public SocialProfileResponse getAbout(Long userId){
        return converttoResponse(repository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Social Profile not found for user")));
    }
    public SocialProfileResponse updateAbout(Long id , SocialProfileRequest request){
        SocialProfile update = repository.findById(id).orElseThrow(()-> new RuntimeException("Social Profile cant be found for the user"));
        if (request.getAbout()!=null) {
            update.setAbout(request.getAbout());
        }
        SocialProfile updated = repository.save(update);
        return converttoResponse(updated);
    }
    public HobbiesResponse addHobby(HobbiesRequest hobby){
        Hobbies response = new Hobbies();
        response.setUserId(hobby.getUserId());
        response.setHobby(hobby.getHobby());
        Hobbies create = hobbyrepo.save(response);
        return converttoHobbyResponse(create);
    }
    public List<HobbiesResponse> getHobby(Long userId){
        return hobbyrepo.findByUserId(userId).stream()
                .map(this::converttoHobbyResponse)
                .collect(Collectors.toList());
    }
    public HobbiesResponse updateHobby(Long id, HobbiesRequest request){
        Hobbies hobby = hobbyrepo.findById(id).orElseThrow(()-> new RuntimeException("Hobby cant be fetched"));
        if (hobby.getHobby()!=null){
            hobby.setHobby(request.getHobby());
        }
        Hobbies updated = hobbyrepo.save(hobby);
        return converttoHobbyResponse(updated);
    }
    public void deleteHobby(Long id){
        hobbyrepo.deleteById(id);
    }
    public SocialProfileResponse converttoResponse(SocialProfile request){
        SocialProfileResponse response = new SocialProfileResponse();
        response.setId(request.getId());
        response.setUserId(request.getUserId());
        response.setAbout(request.getAbout());
        return response;
    }
    public HobbiesResponse converttoHobbyResponse(Hobbies hobby){
        HobbiesResponse response  = new HobbiesResponse();
        response.setId(hobby.getId());
        response.setUserId(hobby.getUserId());
        response.setHobby(hobby.getHobby());
        return response;
    }
}