package com.startahb.crm.tracking.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtTokenUtil {

    @Value("${jwt.secretKey}")
    private String secretKeyString;

    @Value("${jwt.expirationMs:3600000}")
    private Long expirationMs;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(
                secretKeyString.getBytes(StandardCharsets.UTF_8)
        );
    }

    /* ================= CORE ================= */

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(cleanToken(token))
                .getBody();
    }

    private String cleanToken(String token) {
        return token.startsWith("Bearer ")
                ? token.substring(7)
                : token;
    }

    /* ================= USER ================= */

    public Long getUserIdFromToken(String token) {
        Claims claims = extractAllClaims(token);
        Long id = claims.get("userId", Long.class);
        if (id == null) {
            id = claims.get("id", Long.class);
        }
        return id;
    }

    public String getUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    /* ================= ROLES ================= */

    public List<String> getRolesFromToken(String token) {
        Object roles = extractAllClaims(token).get("roles");
        if (roles instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    public Collection<? extends GrantedAuthority> getAuthorities(String token) {
        return getRolesFromToken(token)
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    public boolean hasAnyRole(String token, String... requiredRoles) {
        List<String> tokenRoles = getRolesFromToken(token);
        for (String required : requiredRoles) {
            for (String role : tokenRoles) {
                if (role.equalsIgnoreCase(required)) {
                    return true;
                }
            }
        }
        return false;
    }

    /* ================= VALIDATION ================= */

    public boolean isTokenExpired(String token) {
        Date expiration = extractAllClaims(token).getExpiration();
        return expiration.before(new Date());
    }

    public boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /* ================= REQUEST ================= */

    public String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header;
        }
        return null;
    }
}
