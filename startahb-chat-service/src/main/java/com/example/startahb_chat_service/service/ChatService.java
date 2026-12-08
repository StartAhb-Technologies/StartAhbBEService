package com.example.startahb_chat_service.service;

import com.example.startahb_chat_service.dto.*;
import com.example.startahb_chat_service.entity.ChatMessage;
import com.example.startahb_chat_service.entity.ChatRoom;
import com.example.startahb_chat_service.entity.ChatRoomMember;
import com.example.startahb_chat_service.enums.ChatRoomMemberRole;
import com.example.startahb_chat_service.enums.ChatRoomType;
import com.example.startahb_chat_service.enums.MessageStatus;
import com.example.startahb_chat_service.enums.MessageType;
import com.example.startahb_chat_service.exception.ChatAccessDeniedException;
import com.example.startahb_chat_service.exception.ResourceNotFoundException;
import com.example.startahb_chat_service.mapper.ChatMapper;
import com.example.startahb_chat_service.repository.ChatMessageRepository;
import com.example.startahb_chat_service.repository.ChatRoomMemberRepository;
import com.example.startahb_chat_service.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMapper mapper;
    private final ChatUserService chatUserService;   // signup usernames, for the group notices

    // ==============================
    // SEND MESSAGE (1:1 AND GROUP)
    // ==============================
    @Transactional
    public ChatMessageResponseDTO sendMessage(Long authenticatedSenderId, SendMessageDTO dto) {

        boolean hasReceiver = dto.getReceiverId() != null;
        boolean hasRoom = dto.getChatRoomId() != null;

        if (hasReceiver == hasRoom) {
            throw new IllegalArgumentException(
                    "Provide exactly one of receiverId (for a 1:1 message) or chatRoomId (for a group/existing room message)");
        }

        ChatRoom chatRoom;
        if (hasReceiver) {
            chatRoom = findOrCreateDirectRoom(authenticatedSenderId, dto.getReceiverId());
        } else {
            chatRoom = getRoomOrThrow(dto.getChatRoomId());
            ensureMember(chatRoom.getId(), authenticatedSenderId);
        }

        ChatMessage message = ChatMessage.builder()
                .chatRoomId(chatRoom.getId())
                .senderId(authenticatedSenderId)
                .message(dto.getMessage())
                .messageType(MessageType.TEXT)
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();

        ChatMessage savedMessage = chatMessageRepository.save(message);
        ChatMessageResponseDTO responseDTO = mapper.toDTO(savedMessage);

        broadcastMessage(chatRoom, responseDTO, authenticatedSenderId);

        return responseDTO;
    }

    // ==============================
    // MARK AS DELIVERED
    // ==============================
    public void markAsDelivered(Long messageId) {

        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with id: " + messageId));

        message.setStatus(MessageStatus.DELIVERED);
        chatMessageRepository.save(message);

        messagingTemplate.convertAndSendToUser(
                message.getSenderId().toString(),
                "/queue/status",
                mapper.toDTO(message)
        );
    }

    // ==============================
    // MARK AS READ
    // ==============================
    public void markAsRead(Long messageId) {

        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with id: " + messageId));

        message.setStatus(MessageStatus.READ);
        chatMessageRepository.save(message);

        messagingTemplate.convertAndSendToUser(
                message.getSenderId().toString(),
                "/queue/status",
                mapper.toDTO(message)
        );
    }

    // ==============================
    // GET MESSAGES BY CHAT ROOM (member-only)
    // ==============================
    public List<ChatMessageResponseDTO> getMessages(Long chatRoomId, Long requesterId) {

        getRoomOrThrow(chatRoomId);
        ensureMember(chatRoomId, requesterId);

        List<ChatMessage> messages =
                chatMessageRepository.findByChatRoomIdOrderByCreatedAtAsc(chatRoomId);

        return messages.stream()
                .map(mapper::toDTO)
                .toList();
    }

    // ==============================
    // LIST MY CHAT ROOMS
    // ==============================
    public List<ChatRoomResponseDTO> getMyRooms(Long userId) {

        List<Long> roomIds = chatRoomMemberRepository.findByUserId(userId).stream()
                .map(ChatRoomMember::getChatRoomId)
                .toList();

        List<ChatRoom> rooms = chatRoomRepository.findAllById(roomIds);

        List<ChatRoomResponseDTO> result = new ArrayList<>();
        for (ChatRoom room : rooms) {
            List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(room.getId());
            ChatMessageResponseDTO lastMessage = chatMessageRepository
                    .findFirstByChatRoomIdOrderByCreatedAtDescIdDesc(room.getId())
                    .map(mapper::toDTO)
                    .orElse(null);
            result.add(mapper.toRoomDTO(room, members, lastMessage));
        }
        return result;
    }

    // ==============================
    // CREATE GROUP
    // ==============================
    @Transactional
    public ChatRoomResponseDTO createGroup(Long authenticatedCreatorId, CreateGroupDTO dto) {

        Set<Long> memberIds = new LinkedHashSet<>(dto.getMemberIds());
        memberIds.remove(authenticatedCreatorId);

        if (memberIds.isEmpty()) {
            throw new IllegalArgumentException("A group needs at least one member besides the creator");
        }

        ChatRoom room = chatRoomRepository.save(
                ChatRoom.builder()
                        .type(ChatRoomType.GROUP)
                        .name(dto.getName())
                        .createdBy(authenticatedCreatorId)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        LocalDateTime now = LocalDateTime.now();

        chatRoomMemberRepository.save(ChatRoomMember.builder()
                .chatRoomId(room.getId())
                .userId(authenticatedCreatorId)
                .role(ChatRoomMemberRole.ADMIN)
                .joinedAt(now)
                .build());

        for (Long memberId : memberIds) {
            chatRoomMemberRepository.save(ChatRoomMember.builder()
                    .chatRoomId(room.getId())
                    .userId(memberId)
                    .role(ChatRoomMemberRole.MEMBER)
                    .joinedAt(now)
                    .build());
        }

        // Teams-style first line of the conversation: "<creator> created the group".
        ChatMessageResponseDTO created = saveSystemMessage(
                room, authenticatedCreatorId, chatUserService.nameOf(authenticatedCreatorId) + " created the group");

        List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(room.getId());
        ChatRoomResponseDTO responseDTO = mapper.toRoomDTO(room, members, created);

        // Tell every member (not only the creator) about the new room - after the commit,
        // so their immediate reload of the room list can already see it.
        afterCommit(() -> {
            for (ChatRoomMember member : members) {
                messagingTemplate.convertAndSendToUser(
                        member.getUserId().toString(),
                        "/queue/rooms",
                        responseDTO
                );
            }
        });

        return responseDTO;
    }

    // ==============================
    // RENAME GROUP (any member, like Teams)
    // ==============================
    @Transactional
    public ChatRoomResponseDTO renameGroup(Long roomId, Long authenticatedRequesterId, RenameGroupDTO dto) {

        ChatRoom room = getRoomOrThrow(roomId);
        requireGroup(room);
        ensureMember(roomId, authenticatedRequesterId);

        room.setName(dto.getName());
        chatRoomRepository.save(room);

        List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(roomId);

        ChatMessageResponseDTO notice = broadcastSystemMessage(room, authenticatedRequesterId,
                chatUserService.nameOf(authenticatedRequesterId) + " renamed the group to \"" + dto.getName() + "\"");
        notifyRoomChanged(room, null);

        return mapper.toRoomDTO(room, members, notice);
    }

    // ==============================
    // ADD MEMBERS (any member, like Teams)
    // ==============================
    @Transactional
    public ChatRoomResponseDTO addMembers(Long roomId, Long authenticatedRequesterId, AddMembersDTO dto) {

        ChatRoom room = getRoomOrThrow(roomId);
        requireGroup(room);
        ensureMember(roomId, authenticatedRequesterId);

        LocalDateTime now = LocalDateTime.now();
        List<Long> added = new ArrayList<>();
        for (Long userId : new LinkedHashSet<>(dto.getUserIds())) {
            if (!chatRoomMemberRepository.existsByChatRoomIdAndUserId(roomId, userId)) {
                chatRoomMemberRepository.save(ChatRoomMember.builder()
                        .chatRoomId(roomId)
                        .userId(userId)
                        .role(ChatRoomMemberRole.MEMBER)
                        .joinedAt(now)
                        .build());
                added.add(userId);
            }
        }

        List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(roomId);
        if (added.isEmpty()) {
            return mapper.toRoomDTO(room, members, null);   // nobody new - nothing to announce
        }

        Map<Long, String> names = chatUserService.findUsernames(added);
        List<String> addedNames = added.stream().map(id -> names.getOrDefault(id, "Someone")).toList();
        ChatMessageResponseDTO notice = broadcastSystemMessage(room, authenticatedRequesterId,
                chatUserService.nameOf(authenticatedRequesterId) + " added " + joinNames(addedNames));

        // Everyone in the room - including the people who were just added - reloads its room list.
        notifyRoomChanged(room, null);

        return mapper.toRoomDTO(room, members, notice);
    }

    // ==============================
    // REMOVE MEMBER (admin only)
    // ==============================
    @Transactional
    public ChatRoomResponseDTO removeMember(Long roomId, Long userId, Long requesterId) {

        ChatRoom room = getRoomOrThrow(roomId);
        requireGroup(room);
        ensureAdmin(roomId, requesterId);

        ChatRoomMember target = chatRoomMemberRepository.findByChatRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " is not a member of this room"));

        if (target.getRole() == ChatRoomMemberRole.ADMIN && countAdmins(roomId) <= 1) {
            throw new IllegalStateException("Cannot remove the last admin of the group. Promote another member first.");
        }

        chatRoomMemberRepository.deleteByChatRoomIdAndUserId(roomId, userId);

        List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(roomId);

        ChatMessageResponseDTO notice = broadcastSystemMessage(room, requesterId,
                chatUserService.nameOf(requesterId) + " removed " + chatUserService.nameOf(userId) + " from the group");
        notifyRoomChanged(room, List.of(userId));   // the removed person's list must refresh too

        return mapper.toRoomDTO(room, members, notice);
    }

    // ==============================
    // LEAVE GROUP
    // ==============================
    @Transactional
    public void leaveGroup(Long roomId, Long userId) {

        ChatRoom room = getRoomOrThrow(roomId);
        requireGroup(room);

        ChatRoomMember member = chatRoomMemberRepository.findByChatRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new ChatAccessDeniedException("You are not a member of this room"));

        long remainingAfterLeave = chatRoomMemberRepository.countByChatRoomId(roomId) - 1;

        if (member.getRole() == ChatRoomMemberRole.ADMIN && countAdmins(roomId) <= 1 && remainingAfterLeave > 0) {
            chatRoomMemberRepository.findByChatRoomId(roomId).stream()
                    .filter(m -> !m.getUserId().equals(userId))
                    .min((a, b) -> {
                        if (a.getJoinedAt() == null || b.getJoinedAt() == null) return 0;
                        return a.getJoinedAt().compareTo(b.getJoinedAt());
                    })
                    .ifPresent(next -> {
                        next.setRole(ChatRoomMemberRole.ADMIN);
                        chatRoomMemberRepository.save(next);
                    });
        }

        chatRoomMemberRepository.deleteByChatRoomIdAndUserId(roomId, userId);

        if (remainingAfterLeave > 0) {
            broadcastSystemMessage(room, userId, chatUserService.nameOf(userId) + " left the group");
            notifyRoomChanged(room, null);
        }
    }

    // ==============================
    // INTERNAL HELPERS
    // ==============================

    private ChatRoom findOrCreateDirectRoom(Long user1, Long user2) {

        if (user1 == null || user2 == null) {
            throw new IllegalArgumentException("senderId and receiverId are required for a 1:1 message");
        }

        boolean isSelfChat = user1.equals(user2);

        List<Long> existingRoomIds = isSelfChat
                ? chatRoomMemberRepository.findSelfChatRoomId(user1)
                : chatRoomMemberRepository.findDirectRoomIdsBetween(user1, user2);
        if (!existingRoomIds.isEmpty()) {
            return chatRoomRepository.findById(existingRoomIds.get(0))
                    .orElseThrow(() -> new ResourceNotFoundException("Chat room not found"));
        }

        ChatRoom room = chatRoomRepository.save(
                ChatRoom.builder()
                        .type(ChatRoomType.DIRECT)
                        .createdBy(user1)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        LocalDateTime now = LocalDateTime.now();
        chatRoomMemberRepository.save(ChatRoomMember.builder()
                .chatRoomId(room.getId()).userId(user1).role(ChatRoomMemberRole.MEMBER).joinedAt(now).build());
        if (!isSelfChat) {
            chatRoomMemberRepository.save(ChatRoomMember.builder()
                    .chatRoomId(room.getId()).userId(user2).role(ChatRoomMemberRole.MEMBER).joinedAt(now).build());
        }

        return room;
    }

    private ChatRoom getRoomOrThrow(Long roomId) {
        if (roomId == null) {
            throw new IllegalArgumentException("chatRoomId is required");
        }
        return chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));
    }

    private void requireGroup(ChatRoom room) {
        if (room.getType() != ChatRoomType.GROUP) {
            throw new IllegalStateException("This operation is only valid for group rooms");
        }
    }

    private void ensureMember(Long roomId, Long userId) {
        if (!chatRoomMemberRepository.existsByChatRoomIdAndUserId(roomId, userId)) {
            throw new ChatAccessDeniedException("User " + userId + " is not a member of room " + roomId);
        }
    }

    private void ensureAdmin(Long roomId, Long userId) {
        ChatRoomMember member = chatRoomMemberRepository.findByChatRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new ChatAccessDeniedException("User " + userId + " is not a member of room " + roomId));
        if (member.getRole() != ChatRoomMemberRole.ADMIN) {
            throw new ChatAccessDeniedException("Only a group admin can perform this action");
        }
    }

    private long countAdmins(Long roomId) {
        return chatRoomMemberRepository.findByChatRoomId(roomId).stream()
                .filter(m -> m.getRole() == ChatRoomMemberRole.ADMIN)
                .count();
    }

    private void broadcastMessage(ChatRoom room, ChatMessageResponseDTO dto, Long excludeUserId) {
        if (room.getType() == ChatRoomType.GROUP) {
            messagingTemplate.convertAndSend("/topic/room." + room.getId(), dto);
            return;
        }

        List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(room.getId());
        for (ChatRoomMember member : members) {
            if (!member.getUserId().equals(excludeUserId)) {
                messagingTemplate.convertAndSendToUser(
                        member.getUserId().toString(),
                        "/queue/messages",
                        dto
                );
            }
        }
    }

    /** Persists a SYSTEM notice (group created/renamed/joined/left) without sending it anywhere. */
    private ChatMessageResponseDTO saveSystemMessage(ChatRoom room, Long actorUserId, String text) {
        ChatMessage systemMessage = ChatMessage.builder()
                .chatRoomId(room.getId())
                .senderId(actorUserId)
                .message(text)
                .messageType(MessageType.SYSTEM)
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
        return mapper.toDTO(chatMessageRepository.save(systemMessage));
    }

    /** Persists a SYSTEM notice and pushes it to everyone currently viewing the room. */
    private ChatMessageResponseDTO broadcastSystemMessage(ChatRoom room, Long actorUserId, String text) {
        ChatMessageResponseDTO dto = saveSystemMessage(room, actorUserId, text);
        broadcastMessage(room, dto, null);
        return dto;
    }

    /**
     * Pushes "your room list changed" to every current member (plus anyone in
     * {@code alsoNotify}, e.g. a person who was just removed) so rename / add /
     * remove / leave show up for everyone without a manual reload. Sent after the
     * transaction commits, because the clients react by re-reading the room list.
     */
    private void notifyRoomChanged(ChatRoom room, Collection<Long> alsoNotify) {
        afterCommit(() -> {
            List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoomId(room.getId());
            ChatRoomResponseDTO dto = mapper.toRoomDTO(room, members, null);
            Set<Long> targets = new LinkedHashSet<>();
            members.forEach(m -> targets.add(m.getUserId()));
            if (alsoNotify != null) {
                targets.addAll(alsoNotify);
            }
            for (Long userId : targets) {
                messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/rooms", dto);
            }
        });
    }

    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    /** ["A"] -> "A", ["A","B"] -> "A and B", ["A","B","C"] -> "A, B and C". */
    private String joinNames(List<String> names) {
        if (names.size() <= 1) {
            return names.isEmpty() ? "someone" : names.get(0);
        }
        return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
    }
}