package com.example.startahb_chat_service.dto;

import com.example.startahb_chat_service.enums.PresenceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PresenceEventDTO {
    private Long userId;
    private PresenceStatus status;
}