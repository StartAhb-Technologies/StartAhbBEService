package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.ProfileRequest;
import com.example.Start_up_crm_client_service.dto.ProfileResponse;
import com.example.Start_up_crm_client_service.entity.Profile;
import com.example.Start_up_crm_client_service.repository.ProfileRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private static final String PROFILE_DIR = "uploads/profile/";
    private static final String SIGNATURE_DIR = "uploads/signature/";
    private final ProfileRepository profileRepository;

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(PROFILE_DIR));
            Files.createDirectories(Paths.get(SIGNATURE_DIR));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directories", e);
        }
    }

    private Long getCurrentUserId() {
        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal.getId();
    }

    @Override
    @Transactional
    public ProfileResponse createProfile(ProfileRequest request) {
        Long userId = getCurrentUserId();
        Profile profile = new Profile();
        profile.setUserId(userId);
//    private String saveFile(MultipartFile file, String directory, Long userId, String prefix) throws IOException {
        try {
            if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
                String photoFileName = saveFile(request.getPhoto(), PROFILE_DIR, userId, "photo");
                System.out.println(photoFileName);
                profile.setPhoto(photoFileName);
            }
            if (request.getSignature() != null && !request.getSignature().isEmpty()) {
                String signatureFileName = saveFile(request.getSignature(), SIGNATURE_DIR, userId, "signature");
                System.out.println(signatureFileName);
                profile.setSignature(signatureFileName);
            }
            Profile savedProfile = profileRepository.save(profile);
            return mapToResponse(savedProfile, "Profile created successfully");
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload the profile files", e);
        }
    }

    @Override
    public ProfileResponse getProfile() {
        Long userId = getCurrentUserId();
        Profile profile = profileRepository.findByUserId(userId);
        if (profile == null) {
            return createEmptyResponse(userId, "Profile Not found");
        }
        return mapToResponse(profile, "Profile fetched successfully");
    }

    @Override
    @Transactional
    public ProfileResponse uploadProfilePhoto(MultipartFile photo) {
        Long userId = getCurrentUserId();
        Profile profile = getOrCreateProfile(userId);
        try {
            if (profile.getPhoto() != null) {
                deleteFileFromDisk(profile.getPhoto(), PROFILE_DIR);
            }
            String fileName = saveFile(photo, PROFILE_DIR, userId, "photo");
            profile.setPhoto(fileName);
            profile = profileRepository.save(profile);
            return mapToResponse(profile, "Profile Photo updated successfully");
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload profile Photo", e);
        }
    }

    @Override
    @Transactional
    public void deleteProfilePhoto() {
        Long userId = getCurrentUserId();
        Profile profile = profileRepository.findByUserId(userId);
        if (profile != null && profile.getPhoto() != null) {
            deleteFileFromDisk(profile.getPhoto(), PROFILE_DIR);
            profile.setPhoto(null);
            profileRepository.save(profile);
        }
    }

    @Override
    @Transactional
    public ProfileResponse uploadProfileSignature(MultipartFile signature) {
        Long userId = getCurrentUserId();
        Profile profile = getOrCreateProfile(userId);
        try {
            if (profile.getSignature() != null) {
                deleteFileFromDisk(profile.getSignature(), SIGNATURE_DIR);
            }
            String fileName = saveFile(signature, SIGNATURE_DIR, userId, "signature");
            profile.setSignature(fileName);
            profile = profileRepository.save(profile);
            return mapToResponse(profile, "Signature uploaded successfully");
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload profile signature, Please try again", e);
        }
    }

    @Override
    @Transactional
    public void deleteProfileSignature() {
        Long userId = getCurrentUserId();
        Profile profile = profileRepository.findByUserId(userId);
        if (profile != null && profile.getSignature() != null) {
            deleteFileFromDisk(profile.getSignature(), SIGNATURE_DIR);
            profile.setSignature(null);
            profileRepository.save(profile);
        }
    }

    private String saveFile(MultipartFile file, String directory, Long userId, String prefix) throws IOException {
        String originalFilename = file.getOriginalFilename();
        System.out.println("This is Original File Name: " +originalFilename);
        String extension = originalFilename != null && originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        System.out.println("This is Extension: "+extension);
        String fileName = userId + "_" + prefix + "_" + UUID.randomUUID() + extension;
        Path targetLocation = Paths.get(directory).resolve(fileName);
        System.out.println(targetLocation.toString());
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }

    private void deleteFileFromDisk(String fileName, String directory) {
        // Prevent NullPointerException if the file name is empty
        if (fileName == null || fileName.trim().isEmpty()) {
            return;
        }
        try {
            Path fileToDeletePath = Paths.get(directory).resolve(fileName).normalize();
            Files.deleteIfExists(fileToDeletePath);
        } catch (IOException e) {
            System.err.println("Could not delete existing file: " + fileName);
        }
    }

    private Profile getOrCreateProfile(Long userId) {
        Profile profile = profileRepository.findByUserId(userId);
        if (profile == null) {
            profile = new Profile();
            profile.setUserId(userId);
        }
        return profile;
    }

    public ProfileResponse mapToResponse(Profile profile, String successMessage) {
        if (profile == null) {
            return null;
        }

        ProfileResponse profileResponse = new ProfileResponse();
        profileResponse.setUserId(profile.getUserId());

        if (profile.getPhoto() != null && !profile.getPhoto().isEmpty()) {
            profileResponse.setPhoto("http://localhost:8080/api/profile/photo/download/" + profile.getPhoto());
        }

        if (profile.getSignature() != null && !profile.getSignature().isEmpty()) {
            profileResponse.setSignature("http://localhost:8080/api/profile/signature/download/" + profile.getSignature());
        }

        profileResponse.setSuccess(successMessage);
        return profileResponse;
    }

    private ProfileResponse createEmptyResponse(Long userId, String message) {
        ProfileResponse profileResponse = new ProfileResponse();
        profileResponse.setUserId(userId);
        profileResponse.setSuccess(message);
        return profileResponse;
    }
}