package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.*;

import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import com.example.Start_up_crm_client_service.service.ClientHrService;
import com.example.Start_up_crm_client_service.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
//@CrossOrigin("*")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final ClientHrService clientHrService;

    // ── CREATE EMPLOYEE ─────────────────────────
    @PostMapping(value = "/add", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeResponse> addEmployee(
            @ModelAttribute AddEmployeeRequest request,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);

        EmployeeResponse response = employeeService.addEmployee(
                request,
                hrData.get("clientCode"),
                hrData.get("companyName")
        );

        return ResponseEntity.ok(response);
    }

    // ── GET ALL ─────────────────────────
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<List<EmployeeResponse>> getAll(Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);

        return ResponseEntity.ok(
                employeeService.getByClientCodeAndCompany(
                        hrData.get("clientCode"),
                        hrData.get("companyName")
                )
        );
    }

    // ── GET BY ID ─────────────────────────
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeResponse> getById(
            @PathVariable Long id,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);

        return ResponseEntity.ok(
                employeeService.getByIdAndClientCode(
                        id,
                        hrData.get("clientCode")
                )
        );
    }

    // ── UPDATE ─────────────────────────
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeResponse> update(
            @PathVariable Long id,
            @RequestBody AddEmployeeRequest request,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);

        return ResponseEntity.ok(
                employeeService.updateEmployee(
                        id,
                        request,
                        hrData.get("clientCode")
                )
        );
    }

    // ── DELETE ─────────────────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<String> delete(
            @PathVariable Long id,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);

        employeeService.deleteEmployee(
                id,
                hrData.get("clientCode"),
                hrData.get("companyName")
        );
        return ResponseEntity.ok("Employee deleted successfully");
    }

    // ── HR CONTEXT FETCH ─────────────────────────
    private Map<String, String> fetchHrData(Authentication authentication) {

        Object principal = authentication.getPrincipal();
        String email;

        if (principal instanceof JwtPrincipal jwt) {
            email = jwt.getUsername();
        } else {
            email = principal.toString();
        }

        var response = clientHrService.getHrByEmail(email);

        if (!response.isSuccess() || response.getData() == null) {
            throw new RuntimeException("HR not found: " + email);
        }
        return response.getData();
    }

    @PostMapping("/work-experience")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<WorkExperienceResponse> createWorkExperience(@RequestBody WorkExperienceRequest workExperienceRequest){
        return ResponseEntity.ok(employeeService.createWorkExperience(workExperienceRequest));
    }

    @PutMapping("/work-experience/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<WorkExperienceResponse> updateWorkExperience(@PathVariable Long id,@RequestBody WorkExperienceRequest workExperienceRequest){
        return ResponseEntity.ok(employeeService.updateWorkExperience(id,workExperienceRequest));
    }

    @GetMapping("/work-experience/all/{employeeId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<List<WorkExperienceResponse>> getAllWorkExperiences(@PathVariable Long employeeId ){
        return ResponseEntity.ok(employeeService.getAllWorkExperiences(employeeId));
    }

    @GetMapping("/work-experience/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<WorkExperienceResponse> getWorkExperienceById(@PathVariable Long id){
        return ResponseEntity.ok(employeeService.getWorkExperienceById(id));
    }

    @DeleteMapping("/work-experience/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public void deleteWorkExperience(@PathVariable Long id){
        employeeService.deleteWorkExperience(id);
    }

    /*   Upload Photo only  */

    @PostMapping(value = "/employeeCard/photo", consumes = "multipart/form-data")
    public ResponseEntity<EmployeeCardResponse> uploadPhoto(
            @ModelAttribute EmployeeCardRequest employeeCardRequest) {
        return ResponseEntity.ok(employeeService.addEmployeeCard(employeeCardRequest));
    }

    /**
     * Upload signature only
     * POST /api/employees/employeeCard/signature
     */
    @PostMapping(value = "/employeeCard/signature", consumes = "multipart/form-data")
    public ResponseEntity<EmployeeCardResponse> uploadSignature(@ModelAttribute EmployeeCardRequest employeeCardRequest) {
        return ResponseEntity.ok(employeeService.addEmployeeCard(employeeCardRequest));
    }

    /**
     * Get employee card
     * GET /api/employees/employeeCard/{employeeId}
     */
    // ============================================

    // GET PHOTO
    // ============================================

    @GetMapping(value = "/employeeCard/photo/{employeeId}", produces = MediaType.IMAGE_JPEG_VALUE)
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<?> getPhoto(@PathVariable Long employeeId) {
        try {
            byte[] imageBytes = employeeService.getPhoto(employeeId);
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

// ============================================
// GET SIGNATURE
// ============================================

    @GetMapping(value = "/employeeCard/signature/{employeeId}", produces = MediaType.IMAGE_JPEG_VALUE)
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<?> getSignature(@PathVariable Long employeeId) {
        try {
            byte[] imageBytes = employeeService.getSignature(employeeId);
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

// ============================================
// GET EMPLOYEE CARD INFO
// ============================================

    @GetMapping("/employeeCard/{employeeId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeCardResponse> getEmployeeCard(@PathVariable Long employeeId) {
        boolean hasPhoto = employeeService.hasPhoto(employeeId);
        boolean hasSignature = employeeService.hasSignature(employeeId);

        EmployeeCardResponse response = new EmployeeCardResponse();
        response.setEmployeeId(employeeId);
        response.setPhoto(hasPhoto);
        response.setSignature(hasSignature);
        response.setSuccess("Employee card info retrieved");

        return ResponseEntity.ok(response);
    }

    // Delete Employee Photo

    @DeleteMapping("/employeeCard/photo/{employeeId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public void deleteEmployeeCardPhoto(@PathVariable Long employeeId){
        employeeService.deleteEmployeeCardPhoto(employeeId);
    }

    // Delete Employee Signature

    @DeleteMapping("/employeeCard/signature/{employeeId}")
    public void  deleteEmployeeCardSignature(@PathVariable Long employeeId){
        employeeService.deleteEmployeeCardSignature(employeeId);
    }
    @PostMapping("/employeeEducation")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeEducationResponse> createEmployeeEducation(@RequestBody EmployeeEducationRequest employeeEducationRequest){
        return ResponseEntity.ok(employeeService.createEmployeeEducation(employeeEducationRequest));
    }
    @GetMapping("/employeeEducation/{employeeId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeEducationResponse> getEmployeeEducation(@PathVariable Long employeeId){
        return ResponseEntity.ok(employeeService.getEmployeeEducation(employeeId));
    }
    @PutMapping("/employeeEducation/{employeeId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<EmployeeEducationResponse> updateEmployeeEducation(@PathVariable Long employeeId, @RequestBody EmployeeEducationRequest employeeEducationRequest){
        return ResponseEntity.ok(employeeService.updateEmployeeEducation(employeeId,employeeEducationRequest));
    }
}