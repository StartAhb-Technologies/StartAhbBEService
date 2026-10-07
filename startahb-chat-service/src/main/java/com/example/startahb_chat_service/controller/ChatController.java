package com.example.startahb_chat_service.controller;

import com.example.startahb_chat_service.dto.*;
import com.example.startahb_chat_service.enums.PresenceStatus;
import com.example.startahb_chat_service.service.ChatService;
import com.example.startahb_chat_service.service.OnlineUserService;
import com.example.startahb_chat_service.service.UserContextService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every identity-bearing field (senderId, creatorId, requesterId, "who am I")
 * is resolved from the authenticated JWT principal via UserContextService -
 * exactly like Teams/Slack: the client never gets to say who it is.
 * The only user IDs a client sends are the IDs of OTHER people
 * (receiverId, memberIds, userId-to-remove), never its own.
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final OnlineUserService onlineUserService;
    private final UserContextService userContextService;

    // ---------- 1:1 AND GROUP MESSAGE SEND ----------
    @PostMapping("/send")
    public ChatMessageResponseDTO send(@Valid @RequestBody SendMessageDTO dto) {
        Long senderId = currentUserId();
        return chatService.sendMessage(senderId, dto);
    }

    @PutMapping("/delivered/{id}")
    public String markDelivered(@PathVariable Long id) {
        chatService.markAsDelivered(id);
        return "Message marked as DELIVERED";
    }

    @PutMapping("/read/{id}")
    public String markRead(@PathVariable Long id) {
        chatService.markAsRead(id);
        return "Message marked as READ";
    }

    @GetMapping("/{chatRoomId}")
    public List<ChatMessageResponseDTO> getMessages(@PathVariable Long chatRoomId) {
        Long requesterId = currentUserId();
        return chatService.getMessages(chatRoomId, requesterId);
    }

    @GetMapping("/my-rooms")
    public List<ChatRoomResponseDTO> getMyRooms() {
        Long userId = currentUserId();
        return chatService.getMyRooms(userId);
    }

    // ---------- GROUP MANAGEMENT ----------
    @PostMapping("/groups")
    public ChatRoomResponseDTO createGroup(@Valid @RequestBody CreateGroupDTO dto) {
        Long creatorId = currentUserId();
        return chatService.createGroup(creatorId, dto);
    }

    @PutMapping("/groups/{roomId}")
    public ChatRoomResponseDTO renameGroup(@PathVariable Long roomId,
                                           @Valid @RequestBody RenameGroupDTO dto) {
        Long requesterId = currentUserId();
        return chatService.renameGroup(roomId, requesterId, dto);
    }

    @PostMapping("/groups/{roomId}/members")
    public ChatRoomResponseDTO addMembers(@PathVariable Long roomId,
                                          @Valid @RequestBody AddMembersDTO dto) {
        Long requesterId = currentUserId();
        return chatService.addMembers(roomId, requesterId, dto);
    }

    @DeleteMapping("/groups/{roomId}/members/{userId}")
    public ChatRoomResponseDTO removeMember(@PathVariable Long roomId,
                                            @PathVariable Long userId) {
        Long requesterId = currentUserId();
        return chatService.removeMember(roomId, userId, requesterId);
    }

    @PostMapping("/groups/{roomId}/leave")
    public String leaveGroup(@PathVariable Long roomId) {
        Long userId = currentUserId();
        chatService.leaveGroup(roomId, userId);
        return "Left the group successfully";
    }

    @GetMapping("/online-users")
    public Set<Long> onlineUsers() {
        return onlineUserService.getOnlineUsers();
    }

    /**
     * Full presence snapshot (userId -> status for everyone currently connected;
     * anyone absent from this map is OFFLINE). Used to paint status dots on
     * initial page load; live changes after that arrive over /topic/presence.
     */
    @GetMapping("/presence")
    public Map<Long, PresenceStatus> presence() {
        return onlineUserService.getAllPresence();
    }

    // ---------- INTERNAL ----------
    private Long currentUserId() {
        var user = userContextService.getLoggedInUser();
        if (user == null || user.getUserId() == null) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "No authenticated user found on this request");
        }
        return user.getUserId();
    }
}
