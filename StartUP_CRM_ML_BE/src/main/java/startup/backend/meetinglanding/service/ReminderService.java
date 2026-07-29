package startup.backend.meetinglanding.service;

import java.util.List;

import startup.backend.meetinglanding.dto.ReminderDto;
import startup.backend.meetinglanding.entity.Reminder;
import startup.backend.meetinglanding.entity.User;

public interface ReminderService {
    Reminder createReminder(ReminderDto dto, User user);
    List<Reminder> getReminders(User user);
    Reminder updateReminder(Long id, ReminderDto dto, User user);
    void deleteReminder(Long id, User user);
}
