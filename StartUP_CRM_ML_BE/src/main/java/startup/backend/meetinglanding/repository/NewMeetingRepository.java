package startup.backend.meetinglanding.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.meetinglanding.entity.NewMeeting;

import java.util.Optional;

@Repository
public interface NewMeetingRepository extends JpaRepository<NewMeeting, Long> {
    Optional<NewMeeting> findByMeetingId(String meetingId);
}
