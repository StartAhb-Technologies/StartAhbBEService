package com.example.startahb_chat_service.repository;

import com.example.startahb_chat_service.entity.ChatRoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMember, Long> {

    List<ChatRoomMember> findByChatRoomId(Long chatRoomId);

    List<ChatRoomMember> findByUserId(Long userId);

    Optional<ChatRoomMember> findByChatRoomIdAndUserId(Long chatRoomId, Long userId);

    boolean existsByChatRoomIdAndUserId(Long chatRoomId, Long userId);

    long countByChatRoomId(Long chatRoomId);

    void deleteByChatRoomIdAndUserId(Long chatRoomId, Long userId);

    /**
     * Finds the id of an existing DIRECT room that has exactly these two
     * users as members. Used by ChatService to reuse a direct room instead
     * of creating duplicates. A DIRECT room always has exactly 2 members by
     * construction, so matching on type + shared membership is sufficient.
     */
    @Query("""
            SELECT m1.chatRoomId FROM ChatRoomMember m1
            JOIN ChatRoom r ON r.id = m1.chatRoomId
            WHERE r.type = com.example.startahb_chat_service.enums.ChatRoomType.DIRECT
              AND m1.userId = :userId1
              AND EXISTS (
                    SELECT 1 FROM ChatRoomMember m2
                    WHERE m2.chatRoomId = m1.chatRoomId
                      AND m2.userId = :userId2
              )
            """)
    List<Long> findDirectRoomIdsBetween(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /**
     * Finds a user's own "chat with yourself" room: a DIRECT room with
     * exactly ONE member (themselves). Deliberately separate from
     * findDirectRoomIdsBetween — calling that with the same id for both
     * userId1/userId2 would incorrectly match ANY normal 2-person room the
     * user is already in (the self-join trivially satisfies both sides).
     */
    @Query("""
            SELECT m1.chatRoomId FROM ChatRoomMember m1
            JOIN ChatRoom r ON r.id = m1.chatRoomId
            WHERE r.type = com.example.startahb_chat_service.enums.ChatRoomType.DIRECT
              AND m1.userId = :userId
              AND (SELECT COUNT(m2) FROM ChatRoomMember m2 WHERE m2.chatRoomId = m1.chatRoomId) = 1
            """)
    List<Long> findSelfChatRoomId(@Param("userId") Long userId);
}

