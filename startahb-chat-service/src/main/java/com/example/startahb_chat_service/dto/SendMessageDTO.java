package com.example.startahb_chat_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * senderId is NEVER accepted from the client (Teams-style: identity comes
 * from the JWT, never the request body). ChatController resolves it from
 * UserContextService and passes it into ChatService separately.
 */
@Data
public class SendMessageDTO {

    /** Target user for a 1:1 message. Omit when sending to an existing room. */
    private Long receiverId;

    /** Target room for a group (or existing direct) message. Omit for a fresh 1:1 message. */
    private Long chatRoomId;

    @NotBlank(message = "message must not be blank")
    @Size(max = 4000, message = "message must not exceed 4000 characters")
    private String message;
}

