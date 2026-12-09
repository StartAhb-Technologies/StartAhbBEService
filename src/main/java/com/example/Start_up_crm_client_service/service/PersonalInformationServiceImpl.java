package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PersonalInformationRequest;
import com.example.Start_up_crm_client_service.dto.PersonalInformationResponse;
import com.example.Start_up_crm_client_service.entity.UserAddress;
import com.example.Start_up_crm_client_service.entity.UserDocuments;
import com.example.Start_up_crm_client_service.entity.UserPersonal;
import com.example.Start_up_crm_client_service.repository.UserAddressRepository;
import com.example.Start_up_crm_client_service.repository.UserPersonalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.Start_up_crm_client_service.repository.UserDocumentsRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PersonalInformationServiceImpl implements PersonalInformationService {

    private final UserPersonalRepository userPersonalRepository;
    private final UserAddressRepository userAddressRepository;
    private final UserDocumentsRepository userDocumentsRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public PersonalInformationResponse getPersonalInformation(Long userId) {

        UserPersonal personal = userPersonalRepository
                .findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Personal information not found"));

        UserAddress address = userAddressRepository
                .findByUserId(userId)
                .orElse(null);

        return PersonalInformationResponse.builder()

                .userId(personal.getUserId())

                .firstName(personal.getFirstName())
                .lastName(personal.getLastName())
                .designation(personal.getDesignation())

                .panNumber(personal.getPanNumber())
                .aadhaarNumber(personal.getAadhaarNumber())
                .passportNumber(personal.getPassportNumber())
                .passportExpiryDate(personal.getPassportExpiryDate())
                .drivingLicenseNumber(personal.getDrivingLicenseNumber())
                .drivingLicenseExpiryDate(personal.getDrivingLicenseExpiryDate())

                .personalEmail(personal.getEmail())

                .emergencyContactName(personal.getEmergencyContactName())
                .emergencyContactNumber(personal.getEmergencyContactNumber())
                .relationship(personal.getRelationship())
                .isdCode(personal.getIsdCode())

                .currentAddress(address != null ? address.getLine1() : null)
                .country(address != null ? address.getCountry() : null)
                .state(address != null ? address.getState() : null)

                .build();
    }

    @Override
    public PersonalInformationResponse updatePersonalInformation(
            Long userId,
            PersonalInformationRequest request) {

        UserPersonal personal = userPersonalRepository
                .findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Personal information not found"));

        personal.setFirstName(request.getFirstName());
        personal.setLastName(request.getLastName());
        personal.setDesignation(request.getDesignation());

        personal.setEmail(request.getPersonalEmail());

        personal.setPanNumber(request.getPanNumber());
        personal.setAadhaarNumber(request.getAadhaarNumber());
        personal.setPassportNumber(request.getPassportNumber());
        personal.setPassportExpiryDate(request.getPassportExpiryDate());

        personal.setDrivingLicenseNumber(request.getDrivingLicenseNumber());
        personal.setDrivingLicenseExpiryDate(request.getDrivingLicenseExpiryDate());

        personal.setEmergencyContactName(request.getEmergencyContactName());
        personal.setEmergencyContactNumber(request.getEmergencyContactNumber());
        personal.setRelationship(request.getRelationship());
        personal.setIsdCode(request.getIsdCode());

        userPersonalRepository.save(personal);

        UserAddress address = userAddressRepository
                .findByUserId(userId)
                .orElse(
                        UserAddress.builder()
                                .userId(userId)
                                .build()
                );

        address.setLine1(request.getCurrentAddress());
        address.setCountry(request.getCountry());
        address.setState(request.getState());

        userAddressRepository.save(address);

        return getPersonalInformation(userId);
    }

    private UserDocuments uploadFile(Long UserId,
                                     MultipartFile file,
                                     String folder,
                                     boolean profilePhoto) {
        try {

            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            String contentType = file.getContentType();

            if (contentType == null || !contentType.startsWith("image/")) {
                throw new RuntimeException("Only image files are allowed");
            }

            Path uploadPath = Paths.get(uploadDir, folder);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            Path filePath = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(),
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING);

            UserDocuments documents = userDocumentsRepository
                    .findByUserId(UserId)
                    .orElse(
                            UserDocuments.builder()
                                    .userId(UserId)
                                    .build()
                    );

            if (profilePhoto) {
                documents.setProfilePhoto(filePath.toString());
            } else {
                documents.setSignature(filePath.toString());
            }

            return userDocumentsRepository.save(documents);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Override
    public UserDocuments uploadProfilePhoto(Long userId, MultipartFile file) {
        return uploadFile(userId, file, "profile", true);
    }

    @Override
    public UserDocuments uploadSignature(Long userId, MultipartFile file) {
        return uploadFile(userId, file, "signature", false);
    }

    @Override
    public UserDocuments getDocuments(Long userId) {

        return userDocumentsRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Documents not found"));
    }

    @Override
    public void deleteProfilePhoto(Long userId) {

        UserDocuments documents = userDocumentsRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Documents not found"));

        String filePath = documents.getProfilePhoto();

        try {
            if (filePath != null) {
                Files.deleteIfExists(Paths.get(filePath));
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to delete profile photo", e);
        }

        documents.setProfilePhoto(null);

        userDocumentsRepository.save(documents);
    }

    @Override
    public void deleteSignature(Long id) {

        UserDocuments documents = userDocumentsRepository
                .findByUserId(id)
                .orElseThrow(() ->
                        new RuntimeException("Documents not found"));

        String filePath = documents.getSignature();

        try {
            if (filePath != null) {
                Files.deleteIfExists(Paths.get(filePath));
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to delete signature", e);
        }

        documents.setSignature(null);

        userDocumentsRepository.save(documents);
    }
    public String getPanNumber(Long userId){
        UserPersonal response = userPersonalRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No panNumber Found"));
        return response.getPanNumber();
    }
}