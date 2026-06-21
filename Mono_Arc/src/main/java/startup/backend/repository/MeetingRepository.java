package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import startup.backend.entity.Meeting;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    Optional<Meeting> findByMeetingId(String meetingId);
    Optional<Meeting> findByMeetingCode(String meetingCode);
    
    @Query("SELECT DISTINCT m FROM Meeting m LEFT JOIN MeetingParticipant p ON m.id = p.meeting.id WHERE m.hostId = ?1 OR p.userId = ?1")
    List<Meeting> findByUserInvolved(Long userId);
    
    @Query("SELECT DISTINCT m FROM Meeting m LEFT JOIN MeetingParticipant p ON m.id = p.meeting.id WHERE (m.hostId = ?1 OR p.userId = ?1) AND m.startTime > ?2")
    List<Meeting> findUpcomingByUser(Long userId, LocalDateTime now);
    
    @Query("SELECT DISTINCT m FROM Meeting m LEFT JOIN MeetingParticipant p ON m.id = p.meeting.id WHERE (m.hostId = ?1 OR p.userId = ?1) AND m.endTime < ?2")
    List<Meeting> findPastByUser(Long userId, LocalDateTime now);
    
    @Query("SELECT m FROM Meeting m WHERE m.lastUsedAt < ?1")
    List<Meeting> findUnusedMeetings(LocalDateTime cutoffDate);
}