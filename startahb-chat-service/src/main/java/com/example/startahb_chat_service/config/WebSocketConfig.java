package com.example.startahb_chat_service.config;

import com.example.startahb_chat_service.dto.AuthenticatedUserDTO;
import com.example.startahb_chat_service.repository.ChatRoomMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.security.Principal;
import java.util.Map;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor

public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private static final java.util.regex.Pattern ROOM_TOPIC =
            java.util.regex.Pattern.compile("^/topic/room\\.(\\d+)(?:\\.typing)?$");

    private final JwtUtil jwtUtil;
    private final ChatRoomMemberRepository chatRoomMemberRepository;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue", "/topic");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-chat")
                .setAllowedOriginPatterns("http://localhost:4200")
                .addInterceptors(authHandshakeInterceptor())
                .setHandshakeHandler(new org.springframework.web.socket.server.support.DefaultHandshakeHandler() {
                    @Override
                    protected Principal determineUser(ServerHttpRequest request,
                                                      WebSocketHandler wsHandler,
                                                      Map<String, Object> attributes) {
                        Object userId = attributes.get("userId");
                        if (userId != null) {
                            return new StompPrincipal(userId.toString());
                        }
                        return super.determineUser(request, wsHandler, attributes);
                    }
                })
                .withSockJS();
    }

    /**
     * Extracts the JWT from the ?token= query param during the SockJS/WS
     * handshake (native browser WebSockets can't send custom headers), so
     * convertAndSendToUser(...) can resolve the correct user session, and so
     * the subscribe-time membership check below has a Principal to check.
     * Example client connect URL: /ws?token=<JWT>
     */
    private HandshakeInterceptor authHandshakeInterceptor() {
        return new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                           WebSocketHandler wsHandler, Map<String, Object> attributes) {
                String query = request.getURI().getQuery();
                String token = extractParam(query, "token");
                if (token != null && jwtUtil.validateToken(token)) {
                    AuthenticatedUserDTO user = jwtUtil.extractUserDetails(token);
                    if (user != null && user.getUserId() != null) {
                        attributes.put("userId", user.getUserId());
                    }
                }
                return true; // never block the handshake; unauthenticated sockets just won't get a Principal
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                       WebSocketHandler wsHandler, Exception exception) {
                // no-op
            }

            private String extractParam(String query, String key) {
                if (query == null) return null;
                for (String pair : query.split("&")) {
                    String[] kv = pair.split("=", 2);
                    if (kv.length == 2 && kv[0].equals(key)) {
                        return kv[1];
                    }
                }
                return null;
            }
        };
    }

    /**
     * Blocks SUBSCRIBE frames to /topic/room.{roomId} unless the connected
     * user is an actual member of that room, so group broadcasts can only be
     * received by members even though the broker topic itself is shared.
     */
    @Override
    public void configureClientInboundChannel(org.springframework.messaging.simp.config.ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

                if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                    String destination = accessor.getDestination();
                    if (destination != null && destination.startsWith("/topic/room.")) {
                        Principal principal = accessor.getUser();
                        if (principal == null) {
                            throw new org.springframework.messaging.MessagingException(
                                    "Unauthenticated WebSocket session cannot subscribe to a room topic");
                        }
                        Long roomId = parseRoomId(destination);
                        Long userId = parseUserId(principal.getName());
                        if (roomId == null || userId == null
                                || !chatRoomMemberRepository.existsByChatRoomIdAndUserId(roomId, userId)) {
                            throw new org.springframework.messaging.MessagingException(
                                    "Not authorized to subscribe to room " + roomId);
                        }
                    }
                }
                return message;
            }

            /**
             * Room id from "/topic/room.{id}" AND "/topic/room.{id}.typing".
             * (It used to parse everything after "room." as a number, so the
             * ".typing" topic gave "5.typing" -> null -> "Not authorized", and
             * group typing indicators were silently rejected.)
             */
            private Long parseRoomId(String destination) {
                java.util.regex.Matcher m = ROOM_TOPIC.matcher(destination);
                return m.matches() ? Long.valueOf(m.group(1)) : null;
            }

            private Long parseUserId(String name) {
                try {
                    return Long.parseLong(name);
                } catch (Exception e) {
                    return null;
                }
            }
        });
    }
}