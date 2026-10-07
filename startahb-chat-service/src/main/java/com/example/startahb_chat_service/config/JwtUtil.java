package com.example.startahb_chat_service.config;

import com.example.startahb_chat_service.dto.AuthenticatedUserDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

@Component
public class JwtUtil {

    @Value("${jwt.secretKey}")
    private String secretKey;

    private Key getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public AuthenticatedUserDTO extractUserDetails(String token) {
        Claims claims = extractAllClaims(token);

        Long userId = claims.get("userId", Long.class);
        if (userId == null && claims.getSubject() != null) {
            try {
                userId = Long.parseLong(claims.getSubject());
            } catch (NumberFormatException ignored) {}
        }

        String email = claims.get("email", String.class);
        if (email == null) {
            email = claims.getSubject();
        }

        // The Auth service's token currently carries only: sub (email), userId, roles.
        // So the display name is resolved in this order:
        //   1. a "username" claim, if the Auth service ever adds one
        //   2. other common name claims
        //   3. the part of the email before "@"  <- what the dashboard's
        //      "Welcome, <name>!" already shows, so chat matches the first page.
        String username = firstNonBlank(
                claims.get("username", String.class),
                claims.get("preferred_username", String.class),
                claims.get("name", String.class),
                localPart(email));
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);

        return AuthenticatedUserDTO.builder()
                .userId(userId)
                .email(email)
                .username(username)
                .roles(roles)
                .build();
    }
    /** "aadhya@x.com" -> "aadhya"; returns null if there is no usable email. */
    private static String localPart(String email) {
        if (email == null) {
            return null;
        }
        int at = email.indexOf('@');
        String part = at > 0 ? email.substring(0, at) : email;
        return part.isBlank() ? null : part;
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return null;
    }


    public boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}