package com.example.startahb_chat_service.enums;

public enum PresenceStatus {
    AVAILABLE,
    BUSY,
    DO_NOT_DISTURB,
    BE_RIGHT_BACK,
    AWAY,
    /** User is connected but has chosen "Appear offline" — visually identical to a real disconnect for other users. */
    OFFLINE
}