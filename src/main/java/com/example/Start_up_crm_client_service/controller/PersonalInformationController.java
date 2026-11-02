package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.PersonalInformationResponse;
import com.example.Start_up_crm_client_service.dto.PersonalInformationRequest;
import com.example.Start_up_crm_client_service.service.PersonalInformationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.Start_up_crm_client_service.entity.UserDocuments;
import org.springframework.web.multipart.MultipartFile;



@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
//@CrossOrigin("*")
public class PersonalInformationController {

    private final PersonalInformationService personalInformationService;

    @GetMapping("/{id}/personal-details")
    public ResponseEntity<PersonalInformationResponse> getPersonalInformation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                personalInformationService.getPersonalInformation(id)
        );
    }

    @PutMapping("/{id}/personal-details")
    public ResponseEntity<PersonalInformationResponse> updatePersonalInformation(
            @PathVariable Long id,
            @RequestBody PersonalInformationRequest request) {

        return ResponseEntity.ok(
                personalInformationService.updatePersonalInformation(id, request)
        );
    }

    @PostMapping("/{id}/profile-photo")
    public ResponseEntity<UserDocuments> uploadProfilePhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                personalInformationService.uploadProfilePhoto(id, file)
        );
    }

    @PostMapping("/{id}/signature")
    public ResponseEntity<UserDocuments> uploadSignature(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                personalInformationService.uploadSignature(id, file)
        );
    }

    @GetMapping("/{id}/documents")
    public ResponseEntity<UserDocuments> getDocuments(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                personalInformationService.getDocuments(id)
        );
    }

    @DeleteMapping("/{id}/profile-photo")
    public ResponseEntity<String> deleteProfilePhoto(
            @PathVariable Long id) {

        personalInformationService.deleteProfilePhoto(id);

        return ResponseEntity.ok("Profile photo deleted successfully");
    }

    @DeleteMapping("/{id}/signature")
    public ResponseEntity<String> deleteSignature(
            @PathVariable Long id) {

        personalInformationService.deleteSignature(id);

        return ResponseEntity.ok("Signature deleted successfully");
    }

    @GetMapping("/user-pan/{id}")
    public ResponseEntity<String> getUserPan(@PathVariable Long id){
        return ResponseEntity.ok(personalInformationService.getPanNumber(id));
    }



}