package com.example.startahb_chat_service.service;

import com.example.startahb_chat_service.enums.PresenceStatus;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks live presence per user across the full Teams-style status set
 * (AVAILABLE / BUSY / DO_NOT_DISTURB / BE_RIGHT_BACK / AWAY / OFFLINE).
 * A user can have more than one open tab/socket at once, so we reference-count
 * sessions: presence only becomes truly OFFLINE once the LAST session for
 * that user disconnects. While connected, a user may also manually choose
 * OFFLINE themselves ("Appear offline") -- same visible result, different cause.
 */
@Service
public class OnlineUserService {

    private final Map<Long, Integer> sessionCounts = new ConcurrentHashMap<>();
    private final Map<Long, PresenceStatus> statuses = new ConcurrentHashMap<>();

    public synchronized boolean registerSession(Long userId) {
        int newCount = sessionCounts.merge(userId, 1, Integer::sum);
        if (newCount == 1) {
            statuses.put(userId, PresenceStatus.AVAILABLE);
            return true;
        }
        return false;
    }

    public synchronized boolean unregisterSession(Long userId) {
        int newCount = sessionCounts.merge(userId, -1, Integer::sum);
        if (newCount <= 0) {
            sessionCounts.remove(userId);
            statuses.remove(userId);
            return true;
        }
        return false;
    }

    /**
     * Explicit status set by the client itself — any of the six Teams-style
     * values, including OFFLINE ("Appear offline"). Only takes effect if the
     * user currently has an active session.
     */
    public boolean setStatus(Long userId, PresenceStatus status) {
        if (status == null || !sessionCounts.containsKey(userId)) {
            return false;
        }
        statuses.put(userId, status);
        return true;
    }

    public PresenceStatus getStatus(Long userId) {
        return statuses.getOrDefault(userId, PresenceStatus.OFFLINE);
    }

    public Map<Long, PresenceStatus> getAllPresence() {
        return Map.copyOf(statuses);
    }

    public Set<Long> getOnlineUsers() {
        return Set.copyOf(statuses.keySet());
    }
}