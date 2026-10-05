package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.ProfileRequest;
import com.example.Start_up_crm_client_service.dto.ProfileResponse;
import com.example.Start_up_crm_client_service.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileController {

    private static final String PROFILE_DIR = "uploads/profile/";
    private static final String SIGNATURE_DIR = "uploads/signature/";
    private final ProfileService profileService;

    @PostMapping(value = "/add", consumes = {"multipart/form-data"})
    public ResponseEntity<ProfileResponse> addNewProfile(@ModelAttribute ProfileRequest profileRequest) {
        ProfileResponse profile = profileService.createProfile(profileRequest);
        return ResponseEntity.ok(profile);
    }

    @GetMapping
    public ResponseEntity<ProfileResponse> getProfile() {
        ProfileResponse response = profileService.getProfile();
        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/photo", consumes = {"multipart/form-data"})
    public ResponseEntity<ProfileResponse> uploadProfilePhoto(@RequestParam("photo") MultipartFile photo) {
        ProfileResponse response = profileService.uploadProfilePhoto(photo);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/photo")
    public ResponseEntity<ProfileResponse> deleteProfilePhoto() {
        profileService.deleteProfilePhoto();
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/signature", consumes = {"multipart/form-data"})
    public ResponseEntity<ProfileResponse> uploadProfileSignature(@RequestParam("signature") MultipartFile signature) {
        ProfileResponse response = profileService.uploadProfileSignature(signature);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/signature")
    public ResponseEntity<ProfileResponse> deleteProfileSignature() {
        profileService.deleteProfileSignature();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/photo/download/{fileName}")
    public ResponseEntity<Resource> downloadProfilePhoto(@PathVariable String fileName) {
        return loadFileAsResource(fileName, PROFILE_DIR);
    }

    @GetMapping("/signature/download/{fileName}")
    public ResponseEntity<Resource> downloadSignature(@PathVariable String fileName) {
        return loadFileAsResource(fileName, SIGNATURE_DIR);
    }

    private ResponseEntity<Resource> loadFileAsResource(String fileName, String directory) {
        try {
            Path filePath = Paths.get(directory).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                MediaType mediaType = MediaType.IMAGE_JPEG;
                if (fileName.toLowerCase().endsWith(".png")) {
                    mediaType = MediaType.IMAGE_PNG;
                }
                return ResponseEntity.ok().contentType(mediaType).header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"").body(resource);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}