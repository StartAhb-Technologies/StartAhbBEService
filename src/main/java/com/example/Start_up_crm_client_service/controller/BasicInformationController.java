package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.BasicInformationRequest;
import com.example.Start_up_crm_client_service.dto.BasicInformationResponse;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import com.example.Start_up_crm_client_service.service.BasicInformationService;
import com.example.Start_up_crm_client_service.service.ClientHrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/basic-information")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class BasicInformationController {

    private final BasicInformationService basicInformationService;
    private final ClientHrService clientHrService;

    @PostMapping
    public ResponseEntity<BasicInformationResponse> save(
            @RequestBody BasicInformationRequest request,
            Authentication authentication) {

        Map<String, String> hr = fetchHr(authentication);

        return ResponseEntity.ok(
                basicInformationService.saveBasicInformation(
                        request,
                        hr.get("clientCode"),
                        hr.get("companyName")
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<BasicInformationResponse>> getAll(
            Authentication authentication) {

        Map<String, String> hr = fetchHr(authentication);

        return ResponseEntity.ok(
                basicInformationService.getAllBasicInformation(
                        hr.get("clientCode"),
                        hr.get("companyName")
                )
        );
    }

    @GetMapping("/{employeeCode}")
    public ResponseEntity<BasicInformationResponse> getEmployee(
            @PathVariable String employeeCode) {

        return ResponseEntity.ok(
                basicInformationService.getBasicInformation(employeeCode)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<BasicInformationResponse> getMyBasicInformation(
            Authentication authentication) {

        Object principal = authentication.getPrincipal();

        Long userId;

        if (principal instanceof JwtPrincipal jwt) {
            userId = jwt.getId();
        } else {
            throw new RuntimeException("Invalid user");
        }

        return ResponseEntity.ok(
                basicInformationService.getMyBasicInformation(userId)
        );
    }

    @PutMapping("/{employeeCode}")
    public ResponseEntity<BasicInformationResponse> update(
            @PathVariable String employeeCode,
            @RequestBody BasicInformationRequest request) {

        return ResponseEntity.ok(
                basicInformationService.updateBasicInformation(
                        employeeCode,
                        request
                )
        );
    }

    @DeleteMapping("/{employeeCode}")
    public ResponseEntity<String> delete(
            @PathVariable String employeeCode) {

        basicInformationService.deleteBasicInformation(employeeCode);

        return ResponseEntity.ok("Deleted Successfully");
    }

    private Map<String,String> fetchHr(Authentication authentication){

        Object principal = authentication.getPrincipal();

        String email;

        if(principal instanceof JwtPrincipal jwt){

            email = jwt.getUsername();

        }else{

            email = principal.toString();

        }

        var response = clientHrService.getHrByEmail(email);

        if(!response.isSuccess()){

            throw new RuntimeException("HR not found");

        }

        return response.getData();

    }

}