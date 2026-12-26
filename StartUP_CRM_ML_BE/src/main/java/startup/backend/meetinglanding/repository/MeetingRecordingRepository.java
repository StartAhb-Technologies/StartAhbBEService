package startup.backend.meetinglanding.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.meetinglanding.entity.MeetingRecording;

import java.util.List;

@Repository
public interface MeetingRecordingRepository extends JpaRepository<MeetingRecording, Long> {

    List<MeetingRecording> findByHostEmailOrderByCreatedAtDesc(String hostEmail);
    List<MeetingRecording> findByMeetingIdOrderByCreatedAtDesc(String meetingId);

}