package com.example.Start_up_crm_client_service.controller;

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

@RestController
@RequestMapping("api/v1/")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class FamilyInfoController {

    private final FamilyInfoService service;

    @GetMapping("/getfamily-info/{userId}")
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

            JwtPrincipal jwtPrincipal = (JwtPrincipal) authentication.getPrincipal();

            // Set logged-in user's ID
            infoDTO.setUserId(jwtPrincipal.getId());

            // Optional: Print logged-in user details
            System.out.println("Logged In User ID : " + jwtPrincipal.getId());
            System.out.println("Logged In Email   : " + jwtPrincipal.getUsername());

            service.saveFamilyInformation(infoDTO);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("{\"message\":\"Family information saved successfully!\"}");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"Failed to save data.\"}");
        }
    }
}