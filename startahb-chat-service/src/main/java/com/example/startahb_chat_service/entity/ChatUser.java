package com.example.startahb_chat_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * The chat service's own small "contact card" for every user who has opened Chat.
 *
 * Why it exists: the chat service has no user table (users live in the Auth
 * service, which the chat team can't change), and the Auth user list is
 * admin-only. So each time a logged-in user opens Chat we remember their
 * id + display name here, and serve it back as the chat contact list.
 * Table is created automatically (spring.jpa.hibernate.ddl-auto=update).
 */
//@Entity
//@Table(name = "chat_user")
//@Builder
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class ChatUser {
//
//    /** Same id as the Auth service's user id (taken from the JWT "userId" claim). Not auto-generated. */
//    @Id
//    @Column(name = "user_id")
//    private Long userId;
//
//    @Column(length = 255)
//    private String email;
//
//    @Column(length = 255)
//    private String username;
//
//    private LocalDateTime lastSeenAt;
//}
