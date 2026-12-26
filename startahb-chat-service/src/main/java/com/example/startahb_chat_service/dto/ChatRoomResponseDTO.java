package com.example.startahb_chat_service.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ChatRoomResponseDTO {
    private Long id;
    private String type;
    private String name;
    private String createdAt;
    private List<ChatMemberResponseDTO> members;

    /** Most recent message in the room, if any — handy for a chat-list/sidebar UI. */
    private ChatMessageResponseDTO lastMessage;
}
