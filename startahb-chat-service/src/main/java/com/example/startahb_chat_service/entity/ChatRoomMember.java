package com.example.startahb_chat_service.entity;

import com.example.startahb_chat_service.enums.ChatRoomMemberRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Represents one user's membership in one ChatRoom.
 * A DIRECT room always has exactly 2 rows here; a GROUP room can have many.
 *
 * The unique constraint (chat_room_id, user_id) guarantees a user can't be
 * added to the same room twice, which also protects duplicate-direct-room
 * creation logic in ChatService.
 */
@Entity
@Table(
        name = "chat_room_member",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_chat_room_member_room_user",
                columnNames = {"chat_room_id", "user_id"}
        ),
        indexes = {
                @Index(name = "idx_chat_room_member_room", columnList = "chat_room_id"),
                @Index(name = "idx_chat_room_member_user", columnList = "user_id")
        }
)
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_room_id", nullable = false)
    private Long chatRoomId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChatRoomMemberRole role;

    private LocalDateTime joinedAt;
}
