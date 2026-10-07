package com.example.startahb_chat_service.service;

import com.example.startahb_chat_service.dto.ChatUserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Usernames, read straight from the Auth service's "users" table.
 *
 * Auth and Chat use the same MySQL server (localhost:3306, same login) but
 * different schemas: Auth = startup_crm, Chat = startahb_chat. So the chat
 * service can run a plain cross-schema SELECT and get the username every user
 * entered at signup - no own copy of the data, no "register" step, no extra
 * table, and nothing has to change in the Auth service.
 *
 * Read-only: only ever SELECTs id + username (never email, phone, password).
 */
@Slf4j
@Service
public class ChatUserService {

    private final JdbcTemplate jdbc;
    private final String authSchema;
    private final String contactsSql;

    public ChatUserService(JdbcTemplate jdbc,
                           @Value("${auth.db.schema:startup_crm}") String authSchema) {
        // The schema name is spliced into the SQL text, so only allow plain identifiers.
        if (authSchema == null || !authSchema.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("Invalid auth.db.schema: " + authSchema);
        }
        this.jdbc = jdbc;
        this.authSchema = authSchema;
        this.contactsSql = "SELECT id, username FROM `" + authSchema + "`.users "
                + "WHERE username IS NOT NULL AND username <> '' "
                + "ORDER BY username";
    }

    /** Everyone, as a name-only contact list (id + signup username). */
    public List<ChatUserDTO> listContacts() {
        try {
            return jdbc.query(contactsSql,
                    (rs, i) -> new ChatUserDTO(rs.getLong("id"), rs.getString("username")));
        } catch (DataAccessException e) {
            // Typical causes: wrong auth.db.schema, or this DB login can't SELECT on that table.
            log.error("Could not read usernames from {}.users: {}", authSchema, e.getMessage());
            throw e;
        }
    }

    /** id -> signup username for the given users (ids that don't exist are simply missing). */
    public Map<Long, String> findUsernames(Collection<Long> ids) {
        Map<Long, String> result = new HashMap<>();
        if (ids == null || ids.isEmpty()) {
            return result;
        }
        List<Long> distinct = ids.stream().distinct().toList();
        String placeholders = distinct.stream().map(i -> "?").collect(Collectors.joining(","));
        String sql = "SELECT id, username FROM `" + authSchema + "`.users WHERE id IN (" + placeholders + ")";
        try {
            jdbc.query(sql,
                            (rs, i) -> new AbstractMap.SimpleEntry<>(rs.getLong("id"), rs.getString("username")),
                            distinct.toArray())
                    .forEach(e -> result.put(e.getKey(), e.getValue()));
        } catch (DataAccessException e) {
            // Names are only used for the "X added Y" notices - never fail a group action over them.
            log.warn("Could not look up usernames in {}.users: {}", authSchema, e.getMessage());
        }
        return result;
    }

    /** One user's signup username, or "Someone" if it can't be found. */
    public String nameOf(Long id) {
        return id == null ? "Someone" : findUsernames(List.of(id)).getOrDefault(id, "Someone");
    }
}