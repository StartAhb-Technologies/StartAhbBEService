package startup.backend.meetinglanding.filter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import startup.backend.meetinglanding.exception.JwtTokenException;
import startup.backend.meetinglanding.exception.JwtTokenExpiredException;
import startup.backend.meetinglanding.exception.JwtTokenParseException;
import startup.backend.meetinglanding.security.CustomUserDetails;
import startup.backend.meetinglanding.service.CustomUserDetailsServiceImpl;
import startup.backend.meetinglanding.util.JwtTokenUtil;

@RequiredArgsConstructor
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final CustomUserDetailsServiceImpl customUserDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractTokenFromRequest(request);

        try {

            if (Objects.nonNull(token) && isValidJwtFormat(token)) {

                String username = jwtTokenUtil.extractUsername(token);

                if (request.getRequestURI().startsWith("/auth/")) {
                    filterChain.doFilter(request, response);
                    return;
                }

                boolean isTokenValid = jwtTokenUtil.validateToken(token);

                boolean isNoAuthentication =
                        Objects.isNull(
                                SecurityContextHolder
                                        .getContext()
                                        .getAuthentication()
                        );

                if (isTokenValid && isNoAuthentication) {

                    /*
                     * Get roles directly from JWT.
                     */
                    List<String> roles = jwtTokenUtil.extractRoles(token);

                    List<SimpleGrantedAuthority> authorities =
                            roles == null
                                    ? Collections.emptyList()
                                    : roles.stream()
                                    .map(role -> {

                                        /*
                                         * Make sure ROLE_ prefix exists.
                                         */
                                        if (role.startsWith("ROLE_")) {
                                            return new SimpleGrantedAuthority(role);
                                        }

                                        return new SimpleGrantedAuthority(
                                                "ROLE_" + role
                                        );
                                    })
                                    .toList();

                    /*
                     * Load the complete user from the database.
                     *
                     * This gives us:
                     * - user ID
                     * - username
                     * - email
                     * - roles
                     */
                    CustomUserDetails userDetails =
                            (CustomUserDetails)
                                    customUserDetailsService
                                            .loadUserByUsername(username);

                    /*
                     * Create the authentication object.
                     *
                     * Principal:
                     *     CustomUserDetails
                     *
                     * Authorities:
                     *     Roles extracted from JWT
                     */
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    authorities
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    /*
                     * Store authenticated user in SecurityContext.
                     */
                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authentication);

                    System.out.println(
                            "JWT Authentication successful for: " + username
                    );

                    System.out.println(
                            "Logged-in user email: "
                                    + userDetails.getEmail()
                    );

                    System.out.println(
                            "Roles: " + authorities
                    );
                }
            }

        } catch (JwtTokenExpiredException ex) {

            String errorMessage =
                    "JWT Token Expired: The token has expired. Expiration time: "
                            + ex.getMessage();

            logger.error(errorMessage);

            sendErrorResponse(
                    response,
                    errorMessage,
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            return;

        } catch (JwtTokenException | JwtTokenParseException ex) {

            logger.warn(
                    "JWT Token Error: " + ex.getMessage()
            );

            sendErrorResponse(
                    response,
                    ex.getMessage(),
                    HttpServletResponse.SC_BAD_REQUEST
            );

            return;

        } catch (Exception ex) {

            ex.printStackTrace();

            sendErrorResponse(
                    response,
                    ex.getClass().getSimpleName()
                            + ": "
                            + ex.getMessage(),
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendErrorResponse(
            HttpServletResponse response,
            String message,
            int statusCode) throws IOException {

        response.setStatus(statusCode);
        response.setContentType("application/json");

        response.getWriter().write(
                "{\"message\": \"" + message + "\"}"
        );
    }

    private String extractTokenFromRequest(
            HttpServletRequest request) {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }

        return null;
    }

    private boolean isValidJwtFormat(String token) {

        return token.chars()
                .filter(ch -> ch == '.')
                .count() == 2;
    }
}