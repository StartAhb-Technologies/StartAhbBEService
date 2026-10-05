package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.Dependent;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;
import com.example.Start_up_crm_client_service.service.FamilyInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.List;

@RestController
@RequestMapping("/api/v1/family-info")
@RequiredArgsConstructor
public class FamilyInfoController {

    private final FamilyInfoService service;

    @GetMapping("/get-family-info/{userId}")
    public ResponseEntity<FamilyInfo> getFamilyInfo(@PathVariable Long userId) {
        return service.getFamilyInfoByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    @GetMapping("/dependents/{userId}")
    public ResponseEntity<List<Dependent>> getDependents(@PathVariable Long userId) {
        return service.getDependents(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    @PostMapping("/add-family-info")
    public ResponseEntity<String> addFamilyInfo(@RequestBody FamilyInfoDto infoDTO) {
        service.saveFamilyInformation(infoDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("{\"message\":\"Family information saved successfully!\"}");

    }
    @PostMapping("/dependents")
    public ResponseEntity<String> addDependents(@RequestBody DependentDto dependents) {
        service.saveDependent(dependents);
        return ResponseEntity.status(HttpStatus.CREATED).body("{\"message\" : \"Dependents saved  successfully!\"}");
    }
    @PutMapping("/update-family-info/{id}")
    public ResponseEntity<String> updateFamilyInfo(@PathVariable Long id,@RequestBody FamilyInfoDto infoDTO){
        service.updateFamilyInformation(id,infoDTO);
        return ResponseEntity.status(HttpStatus.OK).body("{\"message\":\" Family information updated successfully!\"}" );
    }
    @PutMapping("/update-dependents/{id}")
    public ResponseEntity<String> updateDependents(@PathVariable Long id, @RequestBody DependentDto dependent){
        service.updateDependents(id,dependent);
        return ResponseEntity.status(HttpStatus.OK).body("{\"message\" : \" Dependent updated successfully!\"}");
    }
    @DeleteMapping("/dependents/{id}")
    public void deletedependent(@PathVariable Long id){
        service.deleteDependent(id);

    }
    @DeleteMapping("/dependents/all/{userId}")
    public void deleteAlldependents(@PathVariable Long userId){
        service.deleteAllDependents(userId);
    }
}
