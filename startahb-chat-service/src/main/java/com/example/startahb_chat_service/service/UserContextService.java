package com.example.startahb_chat_service.service;

import com.example.startahb_chat_service.dto.AuthenticatedUserDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserContextService {

    public AuthenticatedUserDTO getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUserDTO) {
            return (AuthenticatedUserDTO) auth.getPrincipal();
        }
        return null;
    }

    public String getLoggedInUserEmail() {
        AuthenticatedUserDTO user = getLoggedInUser();
        return user != null ? user.getEmail() : null;
    }
}