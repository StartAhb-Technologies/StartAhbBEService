package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import com.example.Start_up_crm_client_service.service.FamilyInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FamilyInfoController {

    private final FamilyInfoService service;

    @GetMapping("/get-family-info/{userId}")
    public ResponseEntity<FamilyInfo> getFamilyInfo(@PathVariable Long userId) {
        return service.getFamilyInfoByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/addfamily-info")
    public ResponseEntity<String> addFamilyInfo(
            @RequestBody FamilyInfoDto infoDTO,
            Authentication authentication) {

        try {

            System.out.println("Step 1");

            if (authentication == null) {
                System.out.println("Authentication is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Authentication is null");
            }

            System.out.println("Step 2");

            System.out.println(authentication.getPrincipal().getClass());

            JwtPrincipal jwtPrincipal = (JwtPrincipal) authentication.getPrincipal();

            System.out.println("Step 3");

            infoDTO.setUserId(jwtPrincipal.getId());

            System.out.println("Step 4");

            service.saveFamilyInformation(infoDTO);

            System.out.println("Step 5");

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Saved Successfully");

        } catch (Exception e) {
               // IMPORTANT: Look at this stack trace
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage()); // Temporarily return the actual error
        }
    }
}