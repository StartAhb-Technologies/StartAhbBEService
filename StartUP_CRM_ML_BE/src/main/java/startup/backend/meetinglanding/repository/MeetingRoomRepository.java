package startup.backend.meetinglanding.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.meetinglanding.dto.MeetingAttendanceDto;
import startup.backend.meetinglanding.dto.MeetingRoomPersonResponse;
import startup.backend.meetinglanding.entity.ChatMessage;
import startup.backend.meetinglanding.entity.MeetingAttendance;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeetingRoomRepository extends JpaRepository<MeetingAttendance, Long> {

    Optional<MeetingAttendance> findByMeetingIdAndUserEmailAndActiveTrue(String meetingId, String userEmail);
    List<MeetingAttendance> findByMeetingIdAndActiveTrue(String meetingId);
    long countByMeetingIdAndActiveTrue(String meetingId);
    List<MeetingAttendance> findByMeetingId(String meetingId);
}