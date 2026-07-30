
package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.*;
import com.example.Start_up_crm_client_service.entity.Employee;
import com.example.Start_up_crm_client_service.entity.EmployeeCard;
import com.example.Start_up_crm_client_service.entity.EmployeeEducation;
import com.example.Start_up_crm_client_service.entity.WorkExperience;
import com.example.Start_up_crm_client_service.repository.EmployeeCardRepository;
import com.example.Start_up_crm_client_service.repository.EmployeeEducationRepository;
import com.example.Start_up_crm_client_service.repository.EmployeeRepository;
import com.example.Start_up_crm_client_service.repository.WorkExperienceRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeEducationRepository employeeEducationRepository;
    private final EmployeeCardRepository employeeCardRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkExperienceRepository workExperienceRepository;
    // ───────────────────────── CREATE ─────────────────────────
    @Override
    public EmployeeResponse addEmployee(
            AddEmployeeRequest request,
            String clientCode,
            String companyName) {

        Employee employee = mapToEntity(request);

        employee.setClientCode(clientCode);
        employee.setCompanyName(companyName);

        return mapToResponse(employeeRepository.save(employee));
    }

    // ───────────────────────── READ ALL ─────────────────────────
    @Override
    public List<EmployeeResponse> getByClientCodeAndCompany(
            String clientCode,
            String companyName) {

        return employeeRepository
                .findByClientCodeAndCompanyName(clientCode, companyName)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ───────────────────────── GET BY ID ─────────────────────────
    @Override
    public EmployeeResponse getByIdAndClientCode(Long id, String clientCode) {

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (!emp.getClientCode().equals(clientCode)) {
            throw new RuntimeException("Access denied");
        }

        return mapToResponse(emp);
    }

    // ───────────────────────── UPDATE ─────────────────────────
    @Override
    public EmployeeResponse updateEmployee(
            Long id,
            AddEmployeeRequest request,
            String clientCode) {

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (!emp.getClientCode().equals(clientCode)) {
            throw new RuntimeException("Access denied");
        }

        updateEntity(emp, request);

        return mapToResponse(employeeRepository.save(emp));
    }

    // ───────────────────────── DELETE ─────────────────────────
    @Override
    public void deleteEmployee(
            Long id,
            String clientCode,
            String companyName) {

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (!emp.getClientCode().equals(clientCode) ||
                !emp.getCompanyName().equals(companyName)) {
            throw new RuntimeException("Access denied");
        }

        employeeRepository.delete(emp);
    }

    // ───────────────────────── MAPPER: REQUEST → ENTITY ─────────────────────────
    private Employee mapToEntity(AddEmployeeRequest r) {

        Employee e = new Employee();

        e.setFirstName(r.getFirstName());
        e.setLastName(r.getLastName());
        e.setFullName(r.getFullName());
        e.setEmail(r.getEmail());
        e.setPhone(r.getPhone());
        e.setDepartment(r.getDepartment());
        e.setDesignation(r.getDesignation());
        e.setRole(r.getRole());
        e.setSalary(r.getSalary());
        e.setEmployeeCode(r.getEmployeeCode());
        e.setJoiningDate(r.getJoiningDate());
        e.setStatus(r.getStatus());
        e.setDateOfBirth(r.getDateOfBirth());
        e.setMaritalStatus(r.getMaritalStatus());
        e.setBloodGroup(r.getBloodGroup());
        e.setPanNumber(r.getPanNumber());
        e.setAadhaarNumber(r.getAadhaarNumber());
        e.setUan(r.getUan());
        e.setBankName(r.getBankName());
        e.setAccountNumber(r.getAccountNumber());
        e.setIfscCode(r.getIfscCode());

        try {
            if (r.getAadhaarDocument() != null)
                e.setAadhaarDocument(r.getAadhaarDocument().getBytes());
            if (r.getPanDocument() != null)
                e.setPanDocument(r.getPanDocument().getBytes());

        } catch (Exception ex) {
            throw new RuntimeException("File processing error");
        }

        return e;
    }

    // ───────────────────────── UPDATE MAPPER ─────────────────────────
    private void updateEntity(Employee e, AddEmployeeRequest r) {

        if (r.getFirstName() != null) e.setFirstName(r.getFirstName());
        if (r.getLastName() != null) e.setLastName(r.getLastName());
        if (r.getPhone() != null) e.setPhone(r.getPhone());
        if (r.getDepartment() != null) e.setDepartment(r.getDepartment());
        if (r.getDesignation() != null) e.setDesignation(r.getDesignation());
        if (r.getRole() != null) e.setRole(r.getRole());
        if (r.getSalary() != null) e.setSalary(r.getSalary());
        if (r.getStatus() != null) e.setStatus(r.getStatus());
    }

    // ───────────────────────── RESPONSE MAPPER ─────────────────────────
    private EmployeeResponse mapToResponse(Employee e) {

        return EmployeeResponse.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .department(e.getDepartment())
                .designation(e.getDesignation())
                .role(e.getRole())
                .salary(e.getSalary())
                .joiningDate(e.getJoiningDate())
                .bloodGroup(e.getBloodGroup())
                .build();
    }


        private Long getCurrentUserId(){
            JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getPrincipal();
            return principal.getId();
        }
        @Transactional
        public WorkExperienceResponse createWorkExperience(WorkExperienceRequest workExperienceRequest) {
            if (workExperienceRequest.isFresher()) {
                throw new RuntimeException("Fresher cannot have work experience");
            }
            Long userId = getCurrentUserId();

            WorkExperience workExperience = new WorkExperience();
            workExperience.setEmployeeId(userId);
            workExperience.setPreviousCompany(workExperienceRequest.getPreviousCompany());
            workExperience.setPreviousDesignation(workExperienceRequest.getPreviousDesignation());
            workExperience.setFromDate(workExperienceRequest.getFromDate());
            workExperience.setToDate(workExperienceRequest.getToDate());
            workExperience.setNoOfMonths(workExperienceRequest.getNoOfMonths());
            workExperience.setJobDescription(workExperienceRequest.getJobDescription());
            workExperience.setFresher(false);

            WorkExperience saved = workExperienceRepository.save(workExperience);
            return convertToResponse(saved);
        }

        @Transactional
        public WorkExperienceResponse updateWorkExperience(Long id, WorkExperienceRequest request) {
            WorkExperience workExperience = workExperienceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Work experience not found with id: " + id));
            if (request.isFresher()) {
                throw new RuntimeException("Fresher cannot have work experience");
            }
                if (request.getPreviousCompany() != null)
                    workExperience.setPreviousCompany(request.getPreviousCompany());
                if (request.getPreviousDesignation() != null)
                    workExperience.setPreviousDesignation(request.getPreviousDesignation());
                if (request.getFromDate() != null)
                    workExperience.setFromDate(request.getFromDate());
                if (request.getToDate() != null)
                    workExperience.setToDate(request.getToDate());
                if (request.getNoOfMonths() >=0)
                    workExperience.setNoOfMonths(request.getNoOfMonths());
                if (request.getJobDescription() != null)
                    workExperience.setJobDescription(request.getJobDescription());
                if (request.getEmployeeId() >0)
                    workExperience.setEmployeeId(request.getEmployeeId());

                WorkExperience updated = workExperienceRepository.save(workExperience);
                return convertToResponse(updated);
        }

        public List<WorkExperienceResponse> getAllWorkExperiences(Long userId) {
            return workExperienceRepository.findByEmployeeId(userId)
                    .stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        }

        public WorkExperienceResponse getWorkExperienceById(Long id) {
            WorkExperience workExperience = workExperienceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Work experience not found with id: " + id));
            return convertToResponse(workExperience);
        }

        @Transactional
        public void deleteWorkExperience(Long id) {
            WorkExperience workExperience = workExperienceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Work experience not found with id: " + id));
            workExperienceRepository.deleteById(id);
        }

        private WorkExperienceResponse convertToResponse(WorkExperience workExperience) {
            WorkExperienceResponse response = new WorkExperienceResponse();
            response.setId(workExperience.getId());
            response.setEmployeeId(workExperience.getEmployeeId());
            response.setPreviousCompany(workExperience.getPreviousCompany());
            response.setPreviousDesignation(workExperience.getPreviousDesignation());
            response.setFromDate(workExperience.getFromDate());
            response.setToDate(workExperience.getToDate());
            response.setNoOfMonths(workExperience.getNoOfMonths());
            response.setJobDescription(workExperience.getJobDescription());
            response.setFresher(workExperience.isFresher());
            return response;
        }
    @Override
    public EmployeeCardResponse addEmployeeCard(EmployeeCardRequest employeeCardRequest) {
        // Check if employee card already exists
        Optional<EmployeeCard> existingCard = employeeCardRepository
                .findByEmployeeId(employeeCardRequest.getEmployeeId());

        EmployeeCard employeeCard;
        if (existingCard.isPresent()) {
            employeeCard = existingCard.get();
        } else {
            employeeCard = new EmployeeCard();
            employeeCard.setEmployeeId(employeeCardRequest.getEmployeeId());
        }

        try {
            if (employeeCardRequest.getPhotoDocument() != null
                    && !employeeCardRequest.getPhotoDocument().isEmpty()) {
                employeeCard.setPhotoDocument(employeeCardRequest.getPhotoDocument().getBytes());
            }
            if (employeeCardRequest.getSignatureDocument() != null
                    && !employeeCardRequest.getSignatureDocument().isEmpty()) {
                employeeCard.setSignatureDocument(employeeCardRequest.getSignatureDocument().getBytes());
            }
        } catch (Exception e) {
            throw new RuntimeException("File Processing Error: " + e.getMessage());
        }

        EmployeeCard saved = employeeCardRepository.save(employeeCard);
        return convertToEmployeeResponse(saved);
    }
    @Override
    public EmployeeCardResponse getEmployeeCard(Long employeeId) {
        EmployeeCard employeeCard = employeeCardRepository
                .findByEmployeeId(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee card not found for employee ID: " + employeeId));
        return convertToEmployeeResponse(employeeCard);
    }
    // In EmployeeServiceImpl.java - REPLACE these methods:

    @Override
    public byte[] getPhoto(Long employeeId) {
        try {
            EmployeeCard employeeCard = employeeCardRepository
                    .findByEmployeeId(employeeId)
                    .orElse(null);

            if (employeeCard != null && employeeCard.getPhotoDocument() != null) {
                return employeeCard.getPhotoDocument();
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public byte[] getSignature(Long employeeId) {
        try {
            EmployeeCard employeeCard = employeeCardRepository
                    .findByEmployeeId(employeeId)
                    .orElse(null);

            if (employeeCard != null && employeeCard.getSignatureDocument() != null) {
                return employeeCard.getSignatureDocument();
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
// In EmployeeServiceImpl.java - REPLACE these methods:

    @Override
    public boolean hasPhoto(Long employeeId) {
        try {
            EmployeeCard employeeCard = employeeCardRepository
                    .findByEmployeeId(employeeId)
                    .orElse(null);

            return employeeCard != null && employeeCard.getPhotoDocument() != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean hasSignature(Long employeeId) {
        try {
            EmployeeCard employeeCard = employeeCardRepository
                    .findByEmployeeId(employeeId)
                    .orElse(null);

            return employeeCard != null && employeeCard.getSignatureDocument() != null;
        } catch (Exception e) {
            return false;
        }
    }

        public void deleteEmployeeCardPhoto(Long employeeId){
            EmployeeCard response = employeeCardRepository.findByEmployeeId(employeeId).orElseThrow(()->new RuntimeException("Employee card not found"));
            response.setPhotoDocument(null);
            employeeCardRepository.save(response);
            convertToEmployeeResponse(response);
        }
        public void deleteEmployeeCardSignature(Long employeeId){
            EmployeeCard response = employeeCardRepository.findByEmployeeId(employeeId).orElseThrow(()->new RuntimeException("Employee card not found"));
            response.setSignatureDocument(null);
            employeeCardRepository.save(response);
            convertToEmployeeResponse(response);
        }
        private EmployeeCardResponse convertToEmployeeResponse(EmployeeCard employeeCard){
            EmployeeCardResponse employeeCardResponse = new EmployeeCardResponse();
            employeeCardResponse.setEmployeeId(employeeCard.getEmployeeId());
            employeeCardResponse.setPhoto(employeeCard.getPhotoDocument()!=null);
            employeeCardResponse.setSignature(employeeCard.getSignatureDocument()!=null);
            employeeCardResponse.setSuccess("success");
            return employeeCardResponse;
        }
        public EmployeeEducationResponse createEmployeeEducation(EmployeeEducationRequest employeeEducationRequest){
            EmployeeEducation employeeEducation = new EmployeeEducation();
            employeeEducation.setEmployeeId(employeeEducationRequest.getEmployeeId());
            employeeEducation.setDegree(employeeEducationRequest.getDegree());
            employeeEducation.setField(employeeEducationRequest.getField());
            employeeEducation.setYear(employeeEducationRequest.getYear());
            employeeEducation.setStatus(employeeEducationRequest.getStatus());
            EmployeeEducation saved = employeeEducationRepository.save(employeeEducation);
            return convertToEducationResponse(saved);
        }
        public EmployeeEducationResponse getEmployeeEducation(Long employeeId){
            return convertToEducationResponse(employeeEducationRepository.findByEmployeeId(employeeId).orElseThrow(() -> new EntityNotFoundException("No Employee found")));
        }
        public EmployeeEducationResponse updateEmployeeEducation(Long id,EmployeeEducationRequest employeeEducationRequest){
            EmployeeEducation employeeEducation = employeeEducationRepository.findByEmployeeId(id).orElseThrow(() -> new RuntimeException("Employee Education Cant be found"));
            if (employeeEducation.getDegree()!=null){
                employeeEducation.setDegree(employeeEducationRequest.getDegree());
            }
            if (employeeEducation.getField()!=null){
                employeeEducation.setField(employeeEducationRequest.getField());
            }
            if (employeeEducation.getYear() >0){
                employeeEducation.setYear(employeeEducationRequest.getYear());
            }
            if (employeeEducation.getStatus() !=null){
                employeeEducation.setStatus(employeeEducationRequest.getStatus());
            }
            EmployeeEducation updated = employeeEducationRepository.save(employeeEducation);
            return convertToEducationResponse(updated);
        }
        private EmployeeEducationResponse convertToEducationResponse(EmployeeEducation employeeEducation){
            EmployeeEducationResponse employeeEducationResponse = new EmployeeEducationResponse();
            employeeEducationResponse.setId(employeeEducation.getId());
            employeeEducationResponse.setEmployeeId(employeeEducation.getEmployeeId());
            employeeEducationResponse.setDegree(employeeEducation.getDegree());
            employeeEducationResponse.setField(employeeEducation.getField());
            employeeEducationResponse.setYear(employeeEducation.getYear());
            employeeEducationResponse.setStatus(employeeEducation.getStatus());
            return employeeEducationResponse;
        }
    }
