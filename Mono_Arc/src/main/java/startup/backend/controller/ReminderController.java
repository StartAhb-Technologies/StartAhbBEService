package startup.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.ReminderDto;
import startup.backend.entity.Reminder;
import startup.backend.service.ReminderService;
import startup.backend.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;
    private final JwtTokenUtil jwtUtil;

    @PostMapping
    public ResponseEntity<Reminder> createReminder(@RequestBody ReminderDto dto, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return ResponseEntity.ok(reminderService.createReminder(dto, userId));
    }

    @GetMapping
    public ResponseEntity<List<Reminder>> getReminders(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return ResponseEntity.ok(reminderService.getReminders(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reminder> updateReminder(@PathVariable Long id, @RequestBody ReminderDto dto, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return ResponseEntity.ok(reminderService.updateReminder(id, dto, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        reminderService.deleteReminder(id, userId);
        return ResponseEntity.noContent().build();
    }
}
