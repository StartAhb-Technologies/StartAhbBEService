package startup.backend.meetinglanding.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import startup.backend.meetinglanding.entity.Reminder;
import startup.backend.meetinglanding.repository.ReminderRepository;
import startup.backend.meetinglanding.service.ReminderServiceImpl;

@Service
@RequiredArgsConstructor
public class ReminderScheduler {

    private final ReminderRepository reminderRepository;
    private final ReminderServiceImpl reminderService;

    @Scheduled(fixedRate = 60000)
    public void checkAndTriggerReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> dueReminders = reminderRepository.findAll().stream()
                .filter(r -> r.getDueDateTime().isBefore(now.plusSeconds(30)) &&
                        r.getDueDateTime().isAfter(now.minusSeconds(30)))
                .toList();
        for (Reminder reminder : dueReminders) {
            System.out.println("🔔 Reminder Triggered: " + reminder.getTitle() + " | Due at: " + reminder.getDueDateTime());
            reminder.setNotified(true);
            reminderRepository.save(reminder);
            reminderService.handleRecurringReminder(reminder);
        }
    }
    @Scheduled(fixedRate = 60000)
    public void deleteExpiredReminders() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        reminderRepository.deleteExpiredReminders(oneHourAgo);
        System.out.println("🗑️ Deleted expired reminders older than: " + oneHourAgo);
    }
}