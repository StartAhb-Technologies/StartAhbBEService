package startup.backend.meetinglanding.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import startup.backend.meetinglanding.dto.ChatMessageDto;
import startup.backend.meetinglanding.service.MeetingRoomService;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    private final MeetingRoomService meetingRoomService;

    @GetMapping("/{meetingId}/history")
    public ResponseEntity<List<ChatMessageDto>> getChatHistory(@PathVariable String meetingId) {
        List<ChatMessageDto> chatHistory = meetingRoomService.getChatHistory(meetingId);
        return ResponseEntity.ok(chatHistory);
    }
}