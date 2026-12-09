package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.*;
import com.example.Start_up_crm_client_service.entity.EmployeeCard;
import com.example.Start_up_crm_client_service.entity.EmployeeEducation;
import com.example.Start_up_crm_client_service.entity.WorkExperience;
import com.example.Start_up_crm_client_service.repository.EmployeeCardRepository;
import com.example.Start_up_crm_client_service.repository.EmployeeEducationRepository;
import com.example.Start_up_crm_client_service.repository.WorkExperienceRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor

public class ProfessionalInformationServiceImpl implements ProfessionalInformationService {
    private final EmployeeEducationRepository employeeEducationRepository;
    private final EmployeeCardRepository employeeCardRepository;
    private final WorkExperienceRepository workExperienceRepository;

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
        recalculateAndUpdateAllExperiences(userId);
        return convertToResponse(saved);
    }

    @Transactional
    public WorkExperienceResponse updateWorkExperience(Long id, WorkExperienceRequest request) {
        WorkExperience workExperience = workExperienceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Work experience not found with id: " + id));
        Long employeeId = request.getEmployeeId();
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
        recalculateAndUpdateAllExperiences(employeeId);
        return convertToResponse(updated);
    }
    public void recalculateAndUpdateAllExperiences(Long employeeId){
        List<WorkExperience> experiences = workExperienceRepository.findByEmployeeId(employeeId);

        if (experiences.isEmpty()) {
            return;
        }

        long totalMonths = 0;
        for (WorkExperience exp : experiences) {
            if (exp.getNoOfMonths() > 0) {
                totalMonths += exp.getNoOfMonths();
            }
        }

        long totalYears = totalMonths / 12;
        for (WorkExperience exp : experiences) {
            exp.setTotalMonths(totalMonths%12);
            exp.setTotalYears(totalYears);
        }
        workExperienceRepository.saveAll(experiences);
    }
    public TotalExperienceResponse getTotalExperience(){
        Long userId = getCurrentUserId();
        List<WorkExperience> req = workExperienceRepository.findByEmployeeId(userId);
        TotalExperienceResponse total = new TotalExperienceResponse();
        total.setEmployeeId(userId);
        if (req.isEmpty()){
            total.setMonths(0);
            total.setYears(0);
            return total;
        }
        WorkExperience workExperience = req.get(0);
        total.setEmployeeId(workExperience.getEmployeeId());
        total.setMonths(workExperience.getTotalMonths());
        total.setYears(workExperience.getTotalYears());
        return total;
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
        Long employeeId = workExperience.getEmployeeId();
        workExperienceRepository.deleteById(id);
        recalculateAndUpdateAllExperiences(employeeId);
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
        employeeEducation.setCollege(employeeEducationRequest.getCollege());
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
        if (employeeEducation.getCollege()!=null){
            employeeEducation.setCollege(employeeEducationRequest.getCollege());
        }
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
        employeeEducationResponse.setCollege(employeeEducation.getCollege());
        employeeEducationResponse.setDegree(employeeEducation.getDegree());
        employeeEducationResponse.setField(employeeEducation.getField());
        employeeEducationResponse.setYear(employeeEducation.getYear());
        employeeEducationResponse.setStatus(employeeEducation.getStatus());
        return employeeEducationResponse;
    }
}
