package startup.backend.controller;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class MeetingWebSocketController {
    
    @MessageMapping("/meeting/{meetingId}/chat")
    @SendTo("/topic/meeting/{meetingId}/chat")
    public Map<String, Object> handleChatMessage(@DestinationVariable String meetingId, Map<String, Object> message) {
        message.put("timestamp", System.currentTimeMillis());
        return message;
    }
    
    @MessageMapping("/meeting/{meetingId}/participant-action")
    @SendTo("/topic/meeting/{meetingId}/participants")
    public Map<String, Object> handleParticipantAction(
            @DestinationVariable String meetingId, 
            Map<String, Object> action) {
        action.put("timestamp", System.currentTimeMillis());
        return action;
    }
    
    @MessageMapping("/meeting/{meetingId}/webrtc-signal")
    @SendTo("/topic/meeting/{meetingId}/signal")
    public Map<String, Object> handleWebRTCSignal(@DestinationVariable String meetingId, Map<String, Object> signal) {
        signal.put("timestamp", System.currentTimeMillis());
        return signal;
    }
    
    @MessageMapping("/meeting/{meetingId}/emoji-reaction")
    @SendTo("/topic/meeting/{meetingId}/reactions")
    public Map<String, Object> handleEmojiReaction(
            @DestinationVariable String meetingId,
            Map<String, Object> reaction) {
        reaction.put("timestamp", System.currentTimeMillis());
        return reaction;
    }
}