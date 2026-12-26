package startup.backend.meetinglanding.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.meetinglanding.entity.MeetingParticipants;

import java.util.List;

@Repository
public interface MeetingParticipantsRepository extends JpaRepository<MeetingParticipants, Long> {

    List<MeetingParticipants> findByMeetingId(String meetingId);
    boolean existsByMeetingIdAndEmailIgnoreCase(String meetingId, String email);
    void deleteByMeetingId(String meetingId);
    void deleteByMeetingIdAndEmail(String meetingId, String email);
    void deleteByMeetingIdAndEmailIn(String meetingId, List<String> emails);
}
