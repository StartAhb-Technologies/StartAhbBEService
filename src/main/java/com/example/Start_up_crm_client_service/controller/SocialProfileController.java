package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.HobbiesRequest;
import com.example.Start_up_crm_client_service.dto.HobbiesResponse;
import com.example.Start_up_crm_client_service.dto.SocialProfileRequest;
import com.example.Start_up_crm_client_service.dto.SocialProfileResponse;
import com.example.Start_up_crm_client_service.service.SocialProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/social-profile")
@RequiredArgsConstructor
public class SocialProfileController {

    private final SocialProfileService socialProfileService;

    @PostMapping("/add")
    public ResponseEntity<SocialProfileResponse> addAbout(@RequestBody SocialProfileRequest request) {

        SocialProfileResponse response = socialProfileService.addAbout(request);

        return ResponseEntity.ok(response);
    }
    @PostMapping("/add-hobby")
    public ResponseEntity<HobbiesResponse> addHobbies(@RequestBody HobbiesRequest request){
        HobbiesResponse response = socialProfileService.addHobby(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/get/{userId}")
    public ResponseEntity<SocialProfileResponse> getProfile(@PathVariable Long userId) {

        SocialProfileResponse response = socialProfileService.getAbout(userId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/get-hobbies/all/{userId}")
    public ResponseEntity<List<HobbiesResponse>> getHobbies(@PathVariable Long userId){
        List<HobbiesResponse> response = socialProfileService.getHobby(userId);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<SocialProfileResponse> updateProfile(
            @PathVariable Long id,
            @RequestBody SocialProfileRequest request) {

        SocialProfileResponse response =
                socialProfileService.updateAbout(id, request);

        return ResponseEntity.ok(response);
    }
    @PutMapping("/update-hobby/{id}")
    public ResponseEntity<HobbiesResponse> updateHobbies(@PathVariable Long id , @RequestBody HobbiesRequest request){
        HobbiesResponse response = socialProfileService.updateHobby(id,request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/delete-hobby/{id}")
    public void deleteHobbies(@PathVariable Long id){
        socialProfileService.deleteHobby(id);
    }
}