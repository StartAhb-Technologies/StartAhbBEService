package com.example.startahb_chat_service.dto;

import com.example.startahb_chat_service.enums.MeetingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingResponseDTO {
    private String id;
    private String title;
    private String description;
    private String hostEmail;
    private String date;
    private String startTime;
    private String endTime;
    private String duration;
    private MeetingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String message;
}