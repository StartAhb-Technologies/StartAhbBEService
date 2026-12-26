package com.example.startahb_chat_service.config;

import com.example.startahb_chat_service.dto.PresenceEventDTO;
import com.example.startahb_chat_service.enums.PresenceStatus;
import com.example.startahb_chat_service.service.OnlineUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

@Slf4j
@Component
@RequiredArgsConstructor
public class PresenceWebSocketEventListener {

    private final OnlineUserService onlineUserService;
    private final SimpMessageSendingOperations messagingTemplate;

    @EventListener
    public void handleConnect(SessionConnectedEvent event) {
        Long userId = extractUserId(event.getUser());
        if (userId == null) return;
        if (onlineUserService.registerSession(userId)) {
            broadcast(userId, PresenceStatus.AVAILABLE);
        }
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Long userId = extractUserId(accessor.getUser());
        if (userId == null) return;
        if (onlineUserService.unregisterSession(userId)) {
            broadcast(userId, PresenceStatus.OFFLINE);
        }
    }

    private void broadcast(Long userId, PresenceStatus status) {
        log.debug("Presence change: user {} is now {}", userId, status);
        messagingTemplate.convertAndSend("/topic/presence", new PresenceEventDTO(userId, status));
    }

    private Long extractUserId(Principal principal) {
        if (principal == null) return null;
        try {
            return Long.parseLong(principal.getName());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}