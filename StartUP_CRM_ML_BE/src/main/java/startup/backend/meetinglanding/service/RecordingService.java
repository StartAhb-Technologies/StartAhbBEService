package startup.backend.meetinglanding.service;

import org.springframework.core.io.Resource;
import startup.backend.meetinglanding.dto.RecordingPermissionResponse;
import startup.backend.meetinglanding.dto.RecordingResponse;
import startup.backend.meetinglanding.entity.MeetingRecording;

import java.util.List;

public interface RecordingService {

    RecordingPermissionResponse getRecordingPermission(String meetingId, String userEmail);
    MeetingRecording startRecording(String meetingId, String userEmail);
    MeetingRecording stopRecording(Long recordingId, String userEmail);
    List<RecordingResponse> getHostRecordings(String userEmail);
    MeetingRecording uploadRecording(
            Long recordingId,
            String userEmail,
            org.springframework.web.multipart.MultipartFile file
    );
    Resource getRecordingFile(Long recordingId, String userEmail);
    void shareRecording(
            Long recordingId,
            String hostEmail,
            List<String> recipientEmails
    );

}
