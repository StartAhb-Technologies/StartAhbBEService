package com.example.startahb_chat_service.entity;


import com.example.startahb_chat_service.enums.ChatRoomType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ChatRoom is now member-based (see {@link ChatRoomMember}) instead of the
 * old fixed user1Id/user2Id pair. This lets a room represent either:
 *  - a DIRECT (1:1) chat between exactly two members, or
 *  - a GROUP chat between any number of members.
 *
 * Membership (who belongs to a room and their role) lives in ChatRoomMember,
 * not here.
 */
@Entity
@Table(name = "chat_room")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChatRoomType type;

    /**
     * Display name for GROUP rooms. Always null for DIRECT rooms
     * (the UI derives the display name from the other member's profile).
     */
    @Column(length = 100)
    private String name;

    /**
     * userId of whoever created the room (mainly meaningful for GROUP rooms,
     * where the creator is auto-assigned the ADMIN role).
     */
    private Long createdBy;

    private LocalDateTime createdAt;

}
