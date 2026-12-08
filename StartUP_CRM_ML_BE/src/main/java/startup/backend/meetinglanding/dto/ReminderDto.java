package startup.backend.meetinglanding.dto;

import java.time.LocalDateTime;

import lombok.Data;
import startup.backend.meetinglanding.enums.RecurringType;

@Data
public class ReminderDto {
    private String title;
    private LocalDateTime dueDateTime;
    private Integer notifyBeforeMinutes;
    private String attachmentPath;
    private Boolean recurring;
    private RecurringType recurringType;
    private Boolean notified;
}
