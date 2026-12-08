package startup.backend.meetinglanding.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.meetinglanding.entity.Notification;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.service.NotificationService;
import startup.backend.meetinglanding.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationsController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @GetMapping("/getNotifications")
    public ResponseEntity<?> getMyNotifications(HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            List<Notification> notifications = notificationService.getMyNotifications(userEmail);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long notificationId, HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            notificationService.markAsRead(notificationId, userEmail);
            return ResponseEntity.ok("Notification marked as read");
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @PutMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            notificationService.markAllAsRead(userEmail);
            return ResponseEntity.ok("All notifications marked as read");
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}