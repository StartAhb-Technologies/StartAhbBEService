package startup.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import startup.backend.entity.Meeting;
import startup.backend.repository.MeetingRepository;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingCleanupService {
    
    private final MeetingRepository meetingRepository;
    
    @Scheduled(cron = "0 0 2 * * ?") // Run daily at 2 AM
    public void cleanupUnusedMeetings() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(15);
        List<Meeting> unusedMeetings = meetingRepository.findUnusedMeetings(cutoffDate);
        
        if (!unusedMeetings.isEmpty()) {
            meetingRepository.deleteAll(unusedMeetings);
            log.info("Deleted {} unused meetings older than 15 days", unusedMeetings.size());
        }
    }
}