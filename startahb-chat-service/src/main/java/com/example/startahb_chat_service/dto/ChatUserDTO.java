package com.example.startahb_chat_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Minimal contact-list entry: just id + display name (no email/phone). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatUserDTO {
    private Long id;
    private String username;
}
