package com.example.startahb_chat_service.controller;

import com.example.startahb_chat_service.dto.AuthenticatedUserDTO;
import com.example.startahb_chat_service.dto.ChatUserDTO;
import com.example.startahb_chat_service.service.ChatUserService;
import com.example.startahb_chat_service.service.UserContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Lives under /api/chat/** so the API gateway's existing "startup-chat-service"
// route forwards it (there is no gateway route for /api/users/**).
@RestController
@RequestMapping("/api/chat/users")
@RequiredArgsConstructor
public class UserController {

    private final UserContextService userContextService;
    private final ChatUserService chatUserService;

    /**
     * "Who am I?" - answered from the JWT. (Older frontends may still send a
     * ?displayName= parameter; it is simply ignored - nothing is stored any more.)
     */
    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserDTO> getCurrentUser() {
        AuthenticatedUserDTO user = userContextService.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * Chat contact list (id + signup username) for every user, read from the Auth
     * users table. Open to any authenticated role - unlike the Auth service's
     * admin-only user list.
     */
    @GetMapping
    public ResponseEntity<List<ChatUserDTO>> getContacts() {
        if (userContextService.getLoggedInUser() == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(chatUserService.listContacts());
    }
}