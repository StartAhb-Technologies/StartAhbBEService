package startup.backend.meetinglanding.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import startup.backend.meetinglanding.dto.ReminderDto;
import startup.backend.meetinglanding.entity.Reminder;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.service.ReminderService;
import startup.backend.meetinglanding.util.JwtTokenUtil;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;
    private final JwtTokenUtil jwtUtil;

    @PostMapping
    public ResponseEntity<Reminder> createReminder(@RequestBody ReminderDto dto, HttpServletRequest request) {
        User user = jwtUtil.getCurrentUser(request);
        return ResponseEntity.ok(reminderService.createReminder(dto, user));
    }

    @GetMapping
    public ResponseEntity<List<Reminder>> getReminders(HttpServletRequest request) {
        User user = jwtUtil.getCurrentUser(request);
        return ResponseEntity.ok(reminderService.getReminders(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reminder> updateReminder(@PathVariable Long id, @RequestBody ReminderDto dto, HttpServletRequest request) {
        User user = jwtUtil.getCurrentUser(request);
        return ResponseEntity.ok(reminderService.updateReminder(id, dto, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id, HttpServletRequest request) {
        User user = jwtUtil.getCurrentUser(request);
        reminderService.deleteReminder(id, user);
        return ResponseEntity.noContent().build();
    }
}