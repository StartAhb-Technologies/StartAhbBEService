package startup.backend.meetinglanding.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import startup.backend.meetinglanding.entity.Reminder;
import startup.backend.meetinglanding.entity.User;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByUser(User user);
    Optional<Reminder> findByAttachmentPath(String attachmentPath);
    @Modifying
    @Transactional
    @Query("DELETE FROM Reminder r WHERE r.dueDateTime < :cutoff")
    void deleteExpiredReminders(LocalDateTime cutoff);
}