package com.example.startahb_chat_service.repository;

import com.example.startahb_chat_service.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    // Room lookups are now driven by ChatRoomMemberRepository (member-based),
    // since a room no longer stores its participants directly.
}
