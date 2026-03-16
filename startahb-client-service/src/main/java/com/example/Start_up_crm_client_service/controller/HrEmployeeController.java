package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.*;
import com.example.Start_up_crm_client_service.dto.HrEmployeeDtos.*;
import com.example.Start_up_crm_client_service.service.ClientHrService;
import com.example.Start_up_crm_client_service.service.EmployeeProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * HR-facing endpoints for managing employee profiles.
 * All endpoints require ROLE_ORG (HR role).
 * HR identity + clientCode is derived from JWT via AuthService Feign call.
 */
@RestController
@RequestMapping("/api/v1/hr/employees")
@RequiredArgsConstructor
public class HrEmployeeController {

    private final EmployeeProfileService profileService;
    private final ClientHrService clientHrService;

    // ─────────────────────────────────────────────────────────────
    // CREATE employee (basic info)
    // POST /api/v1/hr/employees
    // ─────────────────────────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<EmployeeProfileResponse> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest req,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(
                profileService.createEmployee(req, hrData.get("clientCode"), hrData.get("companyName")));
    }

    // ─────────────────────────────────────────────────────────────
    // GET all employees
    // GET /api/v1/hr/employees
    // ─────────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<List<EmployeeProfileResponse>> getAllEmployees(
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(profileService.getAllProfiles(hrData.get("clientCode")));
    }

    // ─────────────────────────────────────────────────────────────
    // GET single employee profile
    // GET /api/v1/hr/employees/{id}
    // ─────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<EmployeeProfileResponse> getEmployee(
            @PathVariable Long id,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(profileService.getProfile(id, hrData.get("clientCode")));
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE address section
    // PUT /api/v1/hr/employees/{id}/address
    // ─────────────────────────────────────────────────────────────

    @PutMapping("/{id}/address")
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<EmployeeProfileResponse> updateAddress(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAddressRequest req,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(profileService.updateAddress(id, hrData.get("clientCode"), req));
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE education section
    // PUT /api/v1/hr/employees/{id}/education
    // ─────────────────────────────────────────────────────────────

    @PutMapping("/{id}/education")
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<EmployeeProfileResponse> updateEducation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEducationRequest req,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(profileService.updateEducation(id, hrData.get("clientCode"), req));
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE career section
    // PUT /api/v1/hr/employees/{id}/career
    // ─────────────────────────────────────────────────────────────

    @PutMapping("/{id}/career")
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<EmployeeProfileResponse> updateCareer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCareerRequest req,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(profileService.updateCareer(id, hrData.get("clientCode"), req));
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE emergency contacts section
    // PUT /api/v1/hr/employees/{id}/emergency-contacts
    // ─────────────────────────────────────────────────────────────

    @PutMapping("/{id}/emergency-contacts")
    @PreAuthorize("hasAuthority('ROLE_ORG')")
    public ResponseEntity<EmployeeProfileResponse> updateEmergencyContacts(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEmergencyContactsRequest req,
            Authentication authentication) {

        Map<String, String> hrData = fetchHrData(authentication);
        return ResponseEntity.ok(
                profileService.updateEmergencyContacts(id, hrData.get("clientCode"), req));
    }

    // ─────────────────────────────────────────────────────────────
    // PRIVATE HELPER
    // ─────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private Map<String, String> fetchHrData(Authentication authentication) {
        String email = authentication.getName();
        ClientHrResponse<Map<String, String>> response = clientHrService.getHrByEmail(email);
        if (!response.isSuccess() || response.getData() == null) {
            throw new RuntimeException("HR not found in AuthService for: " + email);
        }
        return (Map<String, String>) response.getData();
    }
}