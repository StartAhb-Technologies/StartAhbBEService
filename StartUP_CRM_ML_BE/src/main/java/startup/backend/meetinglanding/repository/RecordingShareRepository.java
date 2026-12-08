package startup.backend.meetinglanding.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.meetinglanding.entity.RecordingShare;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecordingShareRepository extends JpaRepository<RecordingShare, Long> {

    List<RecordingShare> findByRecordingId(Long recordingId);
    Optional<RecordingShare> findByRecordingIdAndRecipientEmail(Long recordingId, String recipientEmail);

}