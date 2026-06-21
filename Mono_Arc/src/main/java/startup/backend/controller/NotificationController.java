package startup.backend.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.NotificationRequest;
import startup.backend.service.NotificationService;


import java.util.Map;

@RestController
    @RequestMapping("/api/notifications")
    @RequiredArgsConstructor
    public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody NotificationRequest req)  {

        notificationService.sendNotification(req.getSenderId(), req.getReceiverId(), req.getMessage());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Notification sent successfully"
        ));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(
                Map.of(
                        "message", "Notifications loaded",
                        "data", notificationService.getByReceiver(userId)
                )
        );
    }
}