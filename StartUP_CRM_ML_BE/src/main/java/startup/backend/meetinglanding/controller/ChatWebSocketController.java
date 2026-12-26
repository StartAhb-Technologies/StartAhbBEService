package startup.backend.meetinglanding.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import startup.backend.meetinglanding.dto.ChatMessageDto;
import startup.backend.meetinglanding.entity.ChatMessage;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.repository.UserRepository;
import startup.backend.meetinglanding.service.MeetingRoomService;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MeetingRoomService meetingRoomService;
    private final UserRepository userRepository;

    @MessageMapping("/meeting/{meetingId}/chat")
    @SendTo("/topic/meeting/{meetingId}/chat")
    public ChatMessageDto sendMessage(@DestinationVariable String meetingId, ChatMessageDto chatMessageDto, Principal principal) {

        String username = principal.getName();

        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .or(() -> userRepository.findByMobileNo(username))
                .orElseThrow(() -> new RuntimeException("User not found"));

        String senderEmail = user.getEmail();
        ChatMessage savedMessage = meetingRoomService.saveMessage(meetingId, senderEmail, chatMessageDto.getMessage());
        String senderName = user.getFirstName() + " " + user.getLastName();
        return new ChatMessageDto(senderName, savedMessage.getMessage(), savedMessage.getSentAt().toString());
    }
}