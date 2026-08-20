package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.UserHomeRequest;
import com.example.Start_up_crm_client_service.dto.UserHomeResponse;
import com.example.Start_up_crm_client_service.entity.UserHome;
import com.example.Start_up_crm_client_service.repository.UserHomeRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserHomeServiceImpl implements UserHomeService {

    private final UserHomeRepository userHomeRepository;

    private Long getCurrentUserId(){
        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        return principal.getId();
    }

    @Override
    public UserHomeResponse getEmployeeHome() {
        Long employeeId = getCurrentUserId();
        UserHome userHome = userHomeRepository.findByEmployeeId(employeeId).orElse(null);
        return userHome != null ? mapToResponse(userHome) : null;
    }

    @Override
    @Transactional
    public UserHomeResponse createEmployeeHome(UserHomeRequest request) {
        Long userId = getCurrentUserId();
        UserHome userHome = new UserHome();

        userHome.setEmployeeId(userId);
        userHome.setFirstName(request.getFirstName());
        userHome.setLastName(request.getLastName());
        userHome.setPhoneNumber(request.getPhoneNumber());
        userHome.setEmail(request.getEmail());
        userHome.setDepartment(request.getDepartment());
        userHome.setDesignation(request.getDesignation());
        userHome.setJoiningDate(request.getJoiningDate());
        userHome.setStatus(request.getStatus());

        UserHome savedHome = userHomeRepository.save(userHome);
        return mapToResponse(savedHome);
    }

    @Override
    @Transactional
    public UserHomeResponse updateEmployeeHome(UserHomeRequest request) {
        Long employeeId =  getCurrentUserId();
        UserHome userHome = userHomeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee data not found for ID: " + employeeId));
        userHome.setFirstName(request.getFirstName());
        userHome.setLastName(request.getLastName());
        userHome.setPhoneNumber(request.getPhoneNumber());
        userHome.setEmail(request.getEmail());
        userHome.setDepartment(request.getDepartment());
        userHome.setDesignation(request.getDesignation());
        userHome.setJoiningDate(request.getJoiningDate());
        userHome.setStatus(request.getStatus());
        UserHome updatedHome = userHomeRepository.save(userHome);
        return mapToResponse(updatedHome);
    }


    @Override
    public void deleteUserByEmployeeId() {
        Long employeeId = getCurrentUserId();
        userHomeRepository.deleteByEmployeeId(employeeId);
    }

    private UserHomeResponse mapToResponse(UserHome userHome) {
        if (userHome == null) {
            return null;
        }
        UserHomeResponse userHomeResponse = new UserHomeResponse();
        userHomeResponse.setId(userHome.getId());
        userHomeResponse.setEmployeeId(userHome.getEmployeeId());
        userHomeResponse.setFirstName(userHome.getFirstName());
        userHomeResponse.setLastName(userHome.getLastName());
        userHomeResponse.setPhoneNumber(userHome.getPhoneNumber());
        userHomeResponse.setEmail(userHome.getEmail());
        userHomeResponse.setDepartment(userHome.getDepartment());
        userHomeResponse.setDesignation(userHome.getDesignation());
        userHomeResponse.setJoiningDate(userHome.getJoiningDate());
        userHomeResponse.setStatus(userHome.getStatus());
        return userHomeResponse;
    }
}
