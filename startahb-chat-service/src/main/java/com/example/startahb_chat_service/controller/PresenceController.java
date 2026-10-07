package com.example.startahb_chat_service.controller;

import com.example.startahb_chat_service.dto.PresenceEventDTO;
import com.example.startahb_chat_service.dto.TypingEventDTO;
import com.example.startahb_chat_service.enums.PresenceStatus;
import com.example.startahb_chat_service.repository.ChatRoomMemberRepository;
import com.example.startahb_chat_service.service.OnlineUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

/**
 * STOMP (not REST) endpoints, reached at /app/presence and /app/typing from
 * the client (see WebSocketConfig: setApplicationDestinationPrefixes("/app")).
 */
@Controller
@RequiredArgsConstructor
public class PresenceController {

    private final OnlineUserService onlineUserService;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    /**
     * Client explicitly reports its own idle/active state (e.g. ONLINE after
     * activity resumes, AWAY after N minutes idle — see frontend idle timer).
     * senderId always comes from the authenticated principal, never trusted
     * from the payload, so nobody can spoof another user's presence.
     */
    @MessageMapping("/presence")
    public void updatePresence(@Payload PresenceEventDTO incoming, Principal principal) {
        Long userId = parseUserId(principal);
        if (userId == null || incoming.getStatus() == null) {
            return;
        }
        boolean changed = onlineUserService.setStatus(userId, incoming.getStatus());
        if (changed) {
            messagingTemplate.convertAndSend("/topic/presence", new PresenceEventDTO(userId, incoming.getStatus()));
        }
    }

    /**
     * Broadcasts "X is typing" / "X stopped typing" to whoever should see it:
     * group room members via /topic/room.{id}.typing, or the single other
     * party in a 1:1 chat via /user/{receiverId}/queue/typing.
     * Membership is checked the same way WebSocketConfig checks room SUBSCRIBEs,
     * so a client can't fake typing into a room it isn't in.
     */
    @MessageMapping("/typing")
    public void typing(@Payload TypingEventDTO incoming, Principal principal) {
        Long senderId = parseUserId(principal);
        if (senderId == null) {
            return;
        }
        incoming.setSenderId(senderId);

        if (incoming.getChatRoomId() != null) {
            if (!chatRoomMemberRepository.existsByChatRoomIdAndUserId(incoming.getChatRoomId(), senderId)) {
                return; // not a member of that room — ignore
            }
            messagingTemplate.convertAndSend("/topic/room." + incoming.getChatRoomId() + ".typing", incoming);
        } else if (incoming.getReceiverId() != null) {
            messagingTemplate.convertAndSendToUser(
                    incoming.getReceiverId().toString(), "/queue/typing", incoming);
        }
    }

    private Long parseUserId(Principal principal) {
        if (principal == null) {
            return null;
        }
        try {
            return Long.parseLong(principal.getName());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    @SubscribeMapping("/presence-snapshot")
    public Map<Long, PresenceStatus> presenceSnapshot() {
        return onlineUserService.getAllPresence();
    }
}