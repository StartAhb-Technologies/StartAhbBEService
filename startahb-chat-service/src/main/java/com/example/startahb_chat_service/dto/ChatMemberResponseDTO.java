package com.example.startahb_chat_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMemberResponseDTO {
    private Long userId;
    private String role;
    private String joinedAt;
}
