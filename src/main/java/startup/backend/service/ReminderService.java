package startup.backend.service;

import startup.backend.dto.ReminderDto;
import startup.backend.entity.Reminder;

import java.util.List;

public interface ReminderService {
    Reminder createReminder(ReminderDto dto, Long userId);
    List<Reminder> getReminders(Long userId);
    Reminder updateReminder(Long id, ReminderDto dto, Long userId);
    void deleteReminder(Long id, Long userId);
}
