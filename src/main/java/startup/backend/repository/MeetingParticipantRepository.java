package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import startup.backend.entity.MeetingParticipant;
import java.util.List;
import java.util.Optional;

public interface MeetingParticipantRepository extends JpaRepository<MeetingParticipant, Long> {
    
    List<MeetingParticipant> findByMeetingId(Long meetingId);
    
    Optional<MeetingParticipant> findByMeetingIdAndUserId(Long meetingId, Long userId);
    
    List<MeetingParticipant> findByMeetingIdAndStatus(Long meetingId, MeetingParticipant.ParticipantStatus status);
    
    List<MeetingParticipant> findByMeetingIdAndInWaitingRoom(Long meetingId, Boolean inWaitingRoom);
    
    void deleteByMeetingIdAndUserId(Long meetingId, Long userId);
}