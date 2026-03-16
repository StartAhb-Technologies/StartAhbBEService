package org.example.mapper;


import org.example.dto.ChatMessageResponseDTO;
import org.example.entity.ChatMessage;
import org.springframework.stereotype.Component;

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
                .build();
    }
}
