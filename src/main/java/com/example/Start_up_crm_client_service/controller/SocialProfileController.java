package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.SocialProfileRequest;
import com.example.Start_up_crm_client_service.dto.SocialProfileResponse;
import com.example.Start_up_crm_client_service.service.SocialProfileService;
import com.example.Start_up_crm_client_service.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/social-profile")
@RequiredArgsConstructor
public class SocialProfileController {

    private final SocialProfileService socialProfileService;
    private final JwtTokenUtil jwtTokenUtil;

    @PostMapping
    public ResponseEntity<SocialProfileResponse> saveProfile(
            @RequestBody SocialProfileRequest request) {

        SocialProfileResponse response = socialProfileService.saveProfile(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<SocialProfileResponse> getProfile(@PathVariable Long employeeId) {

        System.out.println("Inside Social Profile Controller");

        SocialProfileResponse response = socialProfileService.getProfile(employeeId);

        System.out.println("Response: " + response);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<SocialProfileResponse> getMyProfile(
            @RequestHeader("Authorization") String authHeader) {

        // Remove "Bearer " from the Authorization header
        String token = authHeader.substring(7);

        // Extract userId from JWT
        Long userId = jwtTokenUtil.extractUserId(token);

        System.out.println("Logged in User ID : " + userId);

        SocialProfileResponse response = socialProfileService.getMyProfile(userId);

        return ResponseEntity.ok(response);
    }



    @PutMapping("/{employeeId}")
    public ResponseEntity<SocialProfileResponse> updateProfile(
            @PathVariable Long employeeId,
            @RequestBody SocialProfileRequest request) {

        SocialProfileResponse response =
                socialProfileService.updateProfile(employeeId, request);

        return ResponseEntity.ok(response);
    }
}