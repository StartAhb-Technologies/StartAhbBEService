package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import startup.backend.dto.ReminderDto;
import startup.backend.entity.Reminder;
 import startup.backend.repository.ReminderRepository;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderServiceImpl implements ReminderService {

    private final ReminderRepository reminderRepository;

    @Override
    public Reminder createReminder(ReminderDto dto, Long userId) {
        // TODO : Need to check
        Reminder reminder = Reminder.builder()
                .title(dto.getTitle())
                .dueDateTime(dto.getDueDateTime())
                .notifyBeforeMinutes(dto.getNotifyBeforeMinutes())
                .attachmentPath(dto.getAttachmentPath())
                .userId(userId)
                .recurring(dto.getRecurring())
                .recurringType(dto.getRecurringType())
                .build();
        return reminderRepository.save(reminder);
    }

    @Override
    public List<Reminder> getReminders(Long userId) {
        return reminderRepository.findByUserId(userId);
    }

    @Override
    public Reminder updateReminder(Long id, ReminderDto dto, Long userId) {
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));

        if (!reminder.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        reminder.setTitle(dto.getTitle());
        reminder.setDueDateTime(dto.getDueDateTime());
        reminder.setNotifyBeforeMinutes(dto.getNotifyBeforeMinutes());
        if (reminder.getAttachmentPath() != null && !reminder.getAttachmentPath().equals(dto.getAttachmentPath())) {
            File oldFile = new File(reminder.getAttachmentPath());
            if (oldFile.exists()) {
                oldFile.delete();
            }
        }
        reminder.setAttachmentPath(dto.getAttachmentPath());
        reminder.setRecurring(dto.getRecurring());
        reminder.setRecurringType(dto.getRecurringType());
        return reminderRepository.save(reminder);
    }

    @Override
    public void deleteReminder(Long id, Long userId) {
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));

        if (!reminder.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        if (reminder.getAttachmentPath() != null) {
            File file = new File(reminder.getAttachmentPath());
            if (file.exists()) {
                file.delete();
            }
        }
        reminderRepository.delete(reminder);
    }
    public void handleRecurringReminder(Reminder reminder) {
        if (!Boolean.TRUE.equals(reminder.getRecurring())) return;
        LocalDateTime nextDueDate ;

        switch (reminder.getRecurringType()) {
            case DAILY:
                nextDueDate = reminder.getDueDateTime().plusDays(1);
                break;
            case WEEKLY:
                nextDueDate = reminder.getDueDateTime().plusWeeks(1);
                break;
            case MONTHLY:
                nextDueDate = reminder.getDueDateTime().plusMonths(1);
                break;
            default:
                throw new IllegalArgumentException("Unknown recurring type: " + reminder.getRecurringType());
        }
        Reminder nextReminder = Reminder.builder()
                .title(reminder.getTitle())
                .dueDateTime(nextDueDate)
                .notifyBeforeMinutes(reminder.getNotifyBeforeMinutes())
                .attachmentPath(reminder.getAttachmentPath())
                .userId(reminder.getUserId())
                .recurring(true)
                .recurringType(reminder.getRecurringType())
                .build();
        reminderRepository.save(nextReminder);
    }
}

