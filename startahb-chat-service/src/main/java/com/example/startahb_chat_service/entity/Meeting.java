package com.example.startahb_chat_service.entity;

import com.example.startahb_chat_service.enums.MeetingStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "meetings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Meeting {

    @Id
    private String id; // UUID string matching 42d14265-ca79-462a-8b58-4fbf67c966df

    private String title;
    private String description;
    private String hostEmail;
    private String participantEmail;
    private String date;
    private String startTime;
    private String endTime;
    private String duration;

    @Enumerated(EnumType.STRING)
    private MeetingStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
