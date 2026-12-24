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
import com.example.Start_up_crm_client_service.entity.Client;
import com.example.Start_up_crm_client_service.repository.ClientRepository;
import com.example.Start_up_crm_client_service.feign.AuthServiceClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
//@CrossOrigin("*")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final ClientHrService clientHrService;

    private final AuthServiceClient authServiceClient;
    private final ClientRepository clientRepository;

    // ── CREATE EMPLOYEE ─────────────────────────
    @PostMapping(value = "/add", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ORG')")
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
    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ORG', 'ROLE_ADMIN')")
    public ResponseEntity<List<EmployeeResponse>> getAll(Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        Map<String, String> companyData;

        if (isAdmin) {
            String email = authentication.getPrincipal() instanceof JwtPrincipal jwt
                    ? jwt.getUsername()
                    : authentication.getName();

            UserDto user = authServiceClient.getUserByEmail(email);

            Client client = clientRepository.findByClientCode(user.getClientCode())
                    .orElseThrow(() -> new RuntimeException(
                            "Client not found for Admin: " + email));

            companyData = Map.of(
                    "clientCode", client.getClientCode(),
                    "companyName", client.getCompanyName()
            );
        } else {
            companyData = fetchHrData(authentication);
        }

        return ResponseEntity.ok(
                employeeService.getByClientCodeAndCompany(
                        companyData.get("clientCode"),
                        companyData.get("companyName")
                )
        );
    }
    // ── GET BY ID ─────────────────────────
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ORG')")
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
    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ORG')")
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
    @PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ORG')")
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
}