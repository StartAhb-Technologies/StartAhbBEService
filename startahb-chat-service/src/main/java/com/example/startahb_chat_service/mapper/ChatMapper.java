package com.example.startahb_chat_service.mapper;

import com.example.startahb_chat_service.dto.ChatMemberResponseDTO;
import com.example.startahb_chat_service.dto.ChatMessageResponseDTO;
import com.example.startahb_chat_service.dto.ChatRoomResponseDTO;
import com.example.startahb_chat_service.entity.ChatMessage;
import com.example.startahb_chat_service.entity.ChatRoom;
import com.example.startahb_chat_service.entity.ChatRoomMember;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChatMapper {

    public ChatMessageResponseDTO toDTO(ChatMessage message) {
        return ChatMessageResponseDTO.builder()
                .id(message.getId())
                .chatRoomId(message.getChatRoomId())
                .senderId(message.getSenderId())
                .message(message.getMessage())
                .status(message.getStatus().name())
                .createdAt(message.getCreatedAt().toString())
                .type(message.getMessageType() != null ? message.getMessageType().name() : "TEXT")
                .build();
    }

    public ChatMemberResponseDTO toMemberDTO(ChatRoomMember member) {
        return ChatMemberResponseDTO.builder()
                .userId(member.getUserId())
                .role(member.getRole().name())
                .joinedAt(member.getJoinedAt() != null ? member.getJoinedAt().toString() : null)
                .build();
    }

    public ChatRoomResponseDTO toRoomDTO(ChatRoom room, List<ChatRoomMember> members, ChatMessageResponseDTO lastMessage) {
        return ChatRoomResponseDTO.builder()
                .id(room.getId())
                .type(room.getType().name())
                .name(room.getName())
                .createdAt(room.getCreatedAt() != null ? room.getCreatedAt().toString() : null)
                .members(members.stream().map(this::toMemberDTO).toList())
                .lastMessage(lastMessage)
                .build();
    }
}
