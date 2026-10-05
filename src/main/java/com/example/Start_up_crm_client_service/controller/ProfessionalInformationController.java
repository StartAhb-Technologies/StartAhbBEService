package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.*;
import com.example.Start_up_crm_client_service.service.ProfessionalInformationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RequestMapping("/api/professional")
@RestController
@RequiredArgsConstructor

public class ProfessionalInformationController {

    private final ProfessionalInformationService professionalInformationService;

    @PostMapping("/work-experience")
    public ResponseEntity<WorkExperienceResponse> createWorkExperience(@RequestBody WorkExperienceRequest workExperienceRequest){
        return ResponseEntity.ok(professionalInformationService.createWorkExperience(workExperienceRequest));
    }

    @PutMapping("/work-experience/{id}")
    public ResponseEntity<WorkExperienceResponse> updateWorkExperience(@PathVariable Long id, @RequestBody WorkExperienceRequest workExperienceRequest){
        return ResponseEntity.ok(professionalInformationService.updateWorkExperience(id,workExperienceRequest));
    }

    @GetMapping("/work-experience/all/{employeeId}")
    public ResponseEntity<List<WorkExperienceResponse>> getAllWorkExperiences(@PathVariable Long employeeId ){
        return ResponseEntity.ok(professionalInformationService.getAllWorkExperiences(employeeId));
    }

    @GetMapping("/work-experience/{id}")
    public ResponseEntity<WorkExperienceResponse> getWorkExperienceById(@PathVariable Long id){
        return ResponseEntity.ok(professionalInformationService.getWorkExperienceById(id));
    }
    @GetMapping("/work-experience/total")
    public ResponseEntity<TotalExperienceResponse> getOverAllExperience(){
        return ResponseEntity.ok(professionalInformationService.getTotalExperience());
    }

    @DeleteMapping("/work-experience/{id}")
    public void deleteWorkExperience(@PathVariable Long id){
        professionalInformationService.deleteWorkExperience(id);
    }

    @PostMapping(value = "/employeeCard/photo", consumes = "multipart/form-data")
    public ResponseEntity<EmployeeCardResponse> uploadPhoto(
            @ModelAttribute EmployeeCardRequest employeeCardRequest) {
        return ResponseEntity.ok(professionalInformationService.addEmployeeCard(employeeCardRequest));
    }
    @PostMapping(value = "/employeeCard/signature", consumes = "multipart/form-data")
    public ResponseEntity<EmployeeCardResponse> uploadSignature(
            @ModelAttribute EmployeeCardRequest employeeCardRequest) {


        return ResponseEntity.ok(professionalInformationService.addEmployeeCard(employeeCardRequest));
    }
    @GetMapping(value = "/employeeCard/photo/{employeeId}", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<?> getPhoto(@PathVariable Long employeeId) {
        try {
            byte[] imageBytes = professionalInformationService.getPhoto(employeeId);
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping(value = "/employeeCard/signature/{employeeId}", produces = MediaType.IMAGE_JPEG_VALUE)
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<?> getSignature(@PathVariable Long employeeId) {
        try {
            byte[] imageBytes = professionalInformationService.getSignature(employeeId);
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/employeeCard/{employeeId}")
    public ResponseEntity<EmployeeCardResponse> getEmployeeCard(@PathVariable Long employeeId) {
        boolean hasPhoto = professionalInformationService.hasPhoto(employeeId);
        boolean hasSignature = professionalInformationService.hasSignature(employeeId);

        EmployeeCardResponse response = new EmployeeCardResponse();
        response.setEmployeeId(employeeId);
        response.setPhoto(hasPhoto);
        response.setSignature(hasSignature);
        response.setSuccess("Employee card info retrieved");

        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/employeeCard/photo/{employeeId}")
    public void deleteEmployeeCardPhoto(@PathVariable Long employeeId){
        professionalInformationService.deleteEmployeeCardPhoto(employeeId);
    }
    @DeleteMapping("/employeeCard/signature/{employeeId}")
    public void  deleteEmployeeCardSignature(@PathVariable Long employeeId){
        professionalInformationService.deleteEmployeeCardSignature(employeeId);
    }
    @PostMapping("/employeeEducation")
    public ResponseEntity<EmployeeEducationResponse> createEmployeeEducation(@RequestBody EmployeeEducationRequest employeeEducationRequest){
        return ResponseEntity.ok(professionalInformationService.createEmployeeEducation(employeeEducationRequest));
    }
    @GetMapping("/employeeEducation/{employeeId}")
    public ResponseEntity<EmployeeEducationResponse> getEmployeeEducation(@PathVariable Long employeeId){
        return ResponseEntity.ok(professionalInformationService.getEmployeeEducation(employeeId));
    }
    @PutMapping("/employeeEducation/{employeeId}")
    public ResponseEntity<EmployeeEducationResponse> updateEmployeeEducation(@PathVariable Long employeeId, @RequestBody EmployeeEducationRequest employeeEducationRequest){
        return ResponseEntity.ok(professionalInformationService.updateEmployeeEducation(employeeId,employeeEducationRequest));
    }
}
