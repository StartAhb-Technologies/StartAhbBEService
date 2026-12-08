package com.example.startahb_chat_service.exception;

/**
 * Thrown when a user attempts an action on a chat room they are not
 * authorized for (not a member, or not an admin for an admin-only action).
 * Mapped to HTTP 403 by GlobalExceptionHandler.
 */
public class ChatAccessDeniedException extends RuntimeException {
    public ChatAccessDeniedException(String message) {
        super(message);
    }
}
