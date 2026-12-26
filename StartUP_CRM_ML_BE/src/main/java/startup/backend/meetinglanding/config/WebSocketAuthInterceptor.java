package startup.backend.meetinglanding.config;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import startup.backend.meetinglanding.util.JwtTokenUtil;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtTokenUtil jwtTokenUtil;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authorizationHeader = accessor.getFirstNativeHeader("Authorization");
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                throw new RuntimeException("Authorization token missing");
            }
            String token = authorizationHeader.substring(7);
            if (!jwtTokenUtil.validateToken(token)) {
                throw new RuntimeException("Invalid JWT token");
            }
            String username = jwtTokenUtil.extractUsername(token);
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    java.util.Collections.emptyList()
            );

            accessor.setUser(authentication);
        }

        return message;
    }
}