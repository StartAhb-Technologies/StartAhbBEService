package com.example.startahb_chat_service.controller;

import com.example.startahb_chat_service.dto.AuthenticatedUserDTO;
import com.example.startahb_chat_service.service.UserContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserContextService userContextService;

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserDTO> getCurrentUser() {
        AuthenticatedUserDTO user = userContextService.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(user);
    }
}