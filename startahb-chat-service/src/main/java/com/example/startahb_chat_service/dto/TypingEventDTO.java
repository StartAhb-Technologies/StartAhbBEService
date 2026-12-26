package com.example.startahb_chat_service.dto;

import lombok.Data;

@Data
public class TypingEventDTO {
    private Long chatRoomId;
    private Long receiverId;
    private Long senderId;
    private boolean typing;
}