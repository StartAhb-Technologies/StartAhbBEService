package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.UserHomeRequest;
import com.example.Start_up_crm_client_service.dto.UserHomeResponse;
import com.example.Start_up_crm_client_service.service.UserHomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/userHome")
@RequiredArgsConstructor
public class UserHomeController {

    private final UserHomeService userHomeService;

    @GetMapping("/get")
    public ResponseEntity<UserHomeResponse> getUserHomeData() {
        return ResponseEntity.ok(userHomeService.getEmployeeHome());
    }

    @PostMapping("/add")
    public ResponseEntity<UserHomeResponse> createHomeData(@RequestBody UserHomeRequest userHomeRequest) {
        UserHomeResponse response = userHomeService.createEmployeeHome(userHomeRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/update")
    public ResponseEntity<UserHomeResponse> updateHomeData(@RequestBody UserHomeRequest userHomeRequest) {
        return ResponseEntity.ok(userHomeService.updateEmployeeHome(userHomeRequest));
    }

    @DeleteMapping("/deleteByEmpId")
    @Transactional
    public ResponseEntity<Void> deleteUserHomeDataByEmpId(){
        userHomeService.deleteUserByEmployeeId();
        return ResponseEntity.noContent().build();
    }
}
