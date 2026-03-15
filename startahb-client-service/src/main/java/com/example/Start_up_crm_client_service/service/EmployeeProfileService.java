package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.*;
import com.example.Start_up_crm_client_service.dto.HrEmployeeDtos.*;
import com.example.Start_up_crm_client_service.entity.*;
import com.example.Start_up_crm_client_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeProfileService {

    private final EmployeeRepository employeeRepo;
    private final EmployeeAddressRepository addressRepo;
    private final EmployeeEducationRepository educationRepo;
    private final EmployeeCareerRepository careerRepo;
    private final EmployeeEmergencyContactRepository emergencyRepo;

    // ─────────────────────────────────────────────────────────────
    // HR — Create employee (basic info)
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public EmployeeProfileResponse createEmployee(CreateEmployeeRequest req,
                                                  String clientCode,
                                                  String companyName) {
        Employee emp = Employee.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .fullName(req.getFirstName() + " " + req.getLastName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .gender(req.getGender())
                .maritalStatus(req.getMaritalStatus())
                .dateOfBirth(req.getDateOfBirth())
                .bloodGroup(req.getBloodGroup())
                .department(req.getDepartment())
                .designation(req.getDesignation())
                .salary(req.getSalary())
                .joiningDate(req.getJoiningDate())
                .status(req.getStatus() != null ? req.getStatus() : "ACTIVE")
                .panNumber(req.getPanNumber())
                .aadhaarNumber(req.getAadhaarNumber())
                .uan(req.getUan())
                .bankName(req.getBankName())
                .accountNumber(req.getAccountNumber())
                .ifscCode(req.getIfscCode())
                .clientCode(clientCode)
                .companyName(companyName)
                .build();

        // Generate employee code e.g. EMP-1001
        Employee saved = employeeRepo.save(emp);
        saved.setEmployeeCode("EMP-" + (1000 + saved.getId()));
        saved = employeeRepo.save(saved);

        return toProfileResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────
    // HR — Update address section
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public EmployeeProfileResponse updateAddress(Long employeeId, String clientCode,
                                                 UpdateAddressRequest req) {
        Employee emp = getEmployeeByIdAndClientCode(employeeId, clientCode);

        EmployeeAddress address = addressRepo.findByEmployee_Id(employeeId)
                .orElse(EmployeeAddress.builder().employee(emp).build());

        address.setLine1(req.getLine1());
        address.setLine2(req.getLine2());
        address.setCity(req.getCity());
        address.setState(req.getState());
        address.setPostalCode(req.getPostalCode());
        address.setCountry(req.getCountry());
        addressRepo.save(address);

        return toProfileResponse(employeeRepo.findById(employeeId).get());
    }

    // ─────────────────────────────────────────────────────────────
    // HR — Update education section
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public EmployeeProfileResponse updateEducation(Long employeeId, String clientCode,
                                                   UpdateEducationRequest req) {
        Employee emp = getEmployeeByIdAndClientCode(employeeId, clientCode);

        EmployeeEducation edu = educationRepo.findByEmployee_Id(employeeId)
                .orElse(EmployeeEducation.builder().employee(emp).build());

        edu.setHighestQualification(req.getHighestQualification());
        edu.setSpecialization(req.getSpecialization());
        edu.setUniversity(req.getUniversity());
        edu.setPassedOutYear(req.getPassedOutYear());
        educationRepo.save(edu);

        return toProfileResponse(employeeRepo.findById(employeeId).get());
    }

    // ─────────────────────────────────────────────────────────────
    // HR — Update career section
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public EmployeeProfileResponse updateCareer(Long employeeId, String clientCode,
                                                UpdateCareerRequest req) {
        Employee emp = getEmployeeByIdAndClientCode(employeeId, clientCode);

        EmployeeCareer career = careerRepo.findByEmployee_Id(employeeId)
                .orElse(EmployeeCareer.builder().employee(emp).build());

        if (req.getSkills() != null) {
            career.setSkills(String.join(",", req.getSkills()));
        }
        career.setCertifications(req.getCertifications());
        career.setLinkedInUrl(req.getLinkedInUrl());
        career.setResumeUrl(req.getResumeUrl());
        careerRepo.save(career);

        return toProfileResponse(employeeRepo.findById(employeeId).get());
    }

    // ─────────────────────────────────────────────────────────────
    // HR — Update emergency contacts section
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public EmployeeProfileResponse updateEmergencyContacts(Long employeeId, String clientCode,
                                                           UpdateEmergencyContactsRequest req) {
        Employee emp = getEmployeeByIdAndClientCode(employeeId, clientCode);

        // Replace all existing contacts
        emergencyRepo.deleteByEmployee_Id(employeeId);

        List<EmployeeEmergencyContact> contacts = req.getEmergencyContacts().stream()
                .map(dto -> EmployeeEmergencyContact.builder()
                        .employee(emp)
                        .name(dto.getName())
                        .relation(dto.getRelation())
                        .phone(dto.getPhone())
                        .alternatePhone(dto.getAlternatePhone())
                        .build())
                .collect(Collectors.toList());

        emergencyRepo.saveAll(contacts);

        return toProfileResponse(employeeRepo.findById(employeeId).get());
    }

    // ─────────────────────────────────────────────────────────────
    // HR — Get single employee profile
    // ─────────────────────────────────────────────────────────────

    public EmployeeProfileResponse getProfile(Long employeeId, String clientCode) {
        Employee emp = getEmployeeByIdAndClientCode(employeeId, clientCode);
        return toProfileResponse(emp);
    }

    // ─────────────────────────────────────────────────────────────
    // HR — Get all employees
    // ─────────────────────────────────────────────────────────────

    public List<EmployeeProfileResponse> getAllProfiles(String clientCode) {
        return employeeRepo.findByClientCode(clientCode)
                .stream()
                .map(this::toProfileResponse)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────
    // EMPLOYEE — Patch own profile (only permitted sections)
    // Called AFTER EditPermissionService confirms permission exists
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public EmployeeProfileResponse patchProfile(Long employeeId, PatchProfileRequest req) {
        Employee emp = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // PERSONAL section
        if (req.getPhone() != null)         emp.setPhone(req.getPhone());
        if (req.getMaritalStatus() != null) emp.setMaritalStatus(req.getMaritalStatus());

        // ADDRESS section
        if (req.getAddress() != null) {
            AddressDto a = req.getAddress();
            EmployeeAddress address = addressRepo.findByEmployee_Id(employeeId)
                    .orElse(EmployeeAddress.builder().employee(emp).build());
            address.setLine1(a.getLine1());
            address.setLine2(a.getLine2());
            address.setCity(a.getCity());
            address.setState(a.getState());
            address.setPostalCode(a.getPostalCode());
            address.setCountry(a.getCountry());
            addressRepo.save(address);
        }

        // EMERGENCY section
        if (req.getEmergencyContacts() != null) {
            emergencyRepo.deleteByEmployee_Id(employeeId);
            List<EmployeeEmergencyContact> contacts = req.getEmergencyContacts().stream()
                    .map(dto -> EmployeeEmergencyContact.builder()
                            .employee(emp)
                            .name(dto.getName())
                            .relation(dto.getRelation())
                            .phone(dto.getPhone())
                            .alternatePhone(dto.getAlternatePhone())
                            .build())
                    .collect(Collectors.toList());
            emergencyRepo.saveAll(contacts);
        }

        // CAREER section
        if (req.getCareerDetails() != null) {
            CareerDto c = req.getCareerDetails();
            EmployeeCareer career = careerRepo.findByEmployee_Id(employeeId)
                    .orElse(EmployeeCareer.builder().employee(emp).build());
            if (c.getSkills() != null) career.setSkills(String.join(",", c.getSkills()));
            if (c.getCertifications() != null) career.setCertifications(c.getCertifications());
            if (c.getLinkedInUrl() != null)    career.setLinkedInUrl(c.getLinkedInUrl());
            if (c.getResumeUrl() != null)      career.setResumeUrl(c.getResumeUrl());
            careerRepo.save(career);
        }

        // EDUCATION section
        if (req.getEducationalDetails() != null) {
            EducationDto e = req.getEducationalDetails();
            EmployeeEducation edu = educationRepo.findByEmployee_Id(employeeId)
                    .orElse(EmployeeEducation.builder().employee(emp).build());
            if (e.getHighestQualification() != null) edu.setHighestQualification(e.getHighestQualification());
            if (e.getSpecialization() != null)       edu.setSpecialization(e.getSpecialization());
            if (e.getUniversity() != null)           edu.setUniversity(e.getUniversity());
            if (e.getPassedOutYear() != null)        edu.setPassedOutYear(e.getPassedOutYear());
            educationRepo.save(edu);
        }

        employeeRepo.save(emp);
        return toProfileResponse(employeeRepo.findById(employeeId).get());
    }

    // ─────────────────────────────────────────────────────────────
    // Section-filled checks (used by EditPermissionServiceImpl)
    // ─────────────────────────────────────────────────────────────

    public boolean isPersonalDetailsFilled(Long employeeId) {
        return employeeRepo.findById(employeeId)
                .map(e -> e.getPhone() != null && e.getGender() != null)
                .orElse(false);
    }

    public boolean isAddressFilled(Long employeeId) {
        return addressRepo.findByEmployee_Id(employeeId)
                .map(a -> a.getLine1() != null && a.getCity() != null)
                .orElse(false);
    }

    public boolean isEducationFilled(Long employeeId) {
        return educationRepo.findByEmployee_Id(employeeId)
                .map(e -> e.getHighestQualification() != null)
                .orElse(false);
    }

    public boolean isCareerFilled(Long employeeId) {
        return careerRepo.findByEmployee_Id(employeeId)
                .map(c -> c.getSkills() != null)
                .orElse(false);
    }

    public boolean isEmergencyFilled(Long employeeId) {
        return !emergencyRepo.findByEmployee_Id(employeeId).isEmpty();
    }

    // Leave and Status are managed by other services — default true if not applicable
    public boolean isLeaveFilled(Long employeeId)  { return true; }
    public boolean isStatusFilled(Long employeeId) { return true; }

    // ─────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────

    private Employee getEmployeeByIdAndClientCode(Long employeeId, String clientCode) {
        Employee emp = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
        if (!emp.getClientCode().equals(clientCode)) {
            throw new RuntimeException("Access denied: employee does not belong to your company");
        }
        return emp;
    }

    public EmployeeProfileResponse toProfileResponse(Employee emp) {
        // Address
        AddressDto addressDto = addressRepo.findByEmployee_Id(emp.getId())
                .map(a -> AddressDto.builder()
                        .line1(a.getLine1()).line2(a.getLine2())
                        .city(a.getCity()).state(a.getState())
                        .postalCode(a.getPostalCode()).country(a.getCountry())
                        .build())
                .orElse(null);

        // Education
        EducationDto educationDto = educationRepo.findByEmployee_Id(emp.getId())
                .map(e -> EducationDto.builder()
                        .highestQualification(e.getHighestQualification())
                        .specialization(e.getSpecialization())
                        .university(e.getUniversity())
                        .passedOutYear(e.getPassedOutYear())
                        .build())
                .orElse(null);

        // Career
        CareerDto careerDto = careerRepo.findByEmployee_Id(emp.getId())
                .map(c -> CareerDto.builder()
                        .skills(c.getSkills() != null
                                ? Arrays.asList(c.getSkills().split(","))
                                : Collections.emptyList())
                        .certifications(c.getCertifications())
                        .linkedInUrl(c.getLinkedInUrl())
                        .resumeUrl(c.getResumeUrl())
                        .build())
                .orElse(null);

        // Emergency contacts
        List<EmergencyContactDto> emergencyDtos = emergencyRepo.findByEmployee_Id(emp.getId())
                .stream()
                .map(ec -> EmergencyContactDto.builder()
                        .name(ec.getName()).relation(ec.getRelation())
                        .phone(ec.getPhone()).alternatePhone(ec.getAlternatePhone())
                        .build())
                .collect(Collectors.toList());

        return EmployeeProfileResponse.builder()
                .id(emp.getId())
                .employeeId(emp.getEmployeeCode())
                .fullName(emp.getFullName())
                .firstName(emp.getFirstName())
                .lastName(emp.getLastName())
                .email(emp.getEmail())
                .phone(emp.getPhone())
                .gender(emp.getGender())
                .maritalStatus(emp.getMaritalStatus())
                .dateOfBirth(emp.getDateOfBirth())
                .bloodGroup(emp.getBloodGroup())
                .designation(emp.getDesignation())
                .department(emp.getDepartment())
                .joiningDate(emp.getJoiningDate())
                .address(addressDto)
                .educationalDetails(educationDto)
                .careerDetails(careerDto)
                .emergencyContacts(emergencyDtos)
                .build();
    }
}