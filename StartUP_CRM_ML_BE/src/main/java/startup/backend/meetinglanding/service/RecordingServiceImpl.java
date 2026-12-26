package startup.backend.meetinglanding.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import startup.backend.meetinglanding.dto.RecordingPermissionResponse;
import startup.backend.meetinglanding.dto.RecordingResponse;
import startup.backend.meetinglanding.entity.MeetingRecording;
import startup.backend.meetinglanding.entity.NewMeeting;
import startup.backend.meetinglanding.entity.RecordingShare;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.repository.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecordingServiceImpl implements RecordingService {

    private final MeetingRecordingRepository meetingRecordingRepository;
    private final NewMeetingRepository newMeetingRepository;
    private final UserRepository userRepository;
    private final String recordingStoragePath = "recordings";
    private final RecordingShareRepository recordingShareRepository;
    private final MeetingParticipantsRepository meetingParticipantsRepository;

    @Override
    public RecordingPermissionResponse getRecordingPermission(
            String meetingId,
            String userEmail
    ) {

        NewMeeting meeting = newMeetingRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        /*
         * CASE 1:
         * Logged-in user is the HOST.
         */
        if (meeting.getHostEmail().equalsIgnoreCase(userEmail)) {

            return new RecordingPermissionResponse(
                    meetingId,
                    "HOST",
                    true,
                    "DATABASE"
            );
        }

        /*
         * CASE 2:
         * Logged-in user is a PARTICIPANT.
         */
        boolean isParticipant = meetingParticipantsRepository.existsByMeetingIdAndEmailIgnoreCase(meetingId, userEmail);

        if (isParticipant) {
            return new RecordingPermissionResponse(
                    meetingId,
                    "PARTICIPANT",
                    true,
                    "LOCAL"
            );
        }

        /*
         * CASE 3:
         * User is neither host nor participant.
         */
        throw new RuntimeException("You are not a host or participant of this meeting");
    }

    @Override
    public MeetingRecording startRecording(String meetingId, String userEmail) {

        NewMeeting meeting = newMeetingRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        if (!meeting.getHostEmail().equalsIgnoreCase(userEmail)) {
            throw new RuntimeException("Only the host can record the meeting");
        }
        MeetingRecording recording = new MeetingRecording();
        recording.setMeetingId(meetingId);
        recording.setHostEmail(userEmail);
        recording.setTitle(meeting.getTitle());
        recording.setStartedAt(LocalDateTime.now());
        recording.setCreatedAt(LocalDateTime.now());
        return meetingRecordingRepository.save(recording);
    }

    @Override
    public MeetingRecording stopRecording(Long recordingId, String userEmail) {

        MeetingRecording recording = meetingRecordingRepository.findById(recordingId)
                .orElseThrow(() -> new RuntimeException("Recording not found: " + recordingId));

        if (!recording.getHostEmail().equalsIgnoreCase(userEmail)) {
            throw new RuntimeException("Only the host can stop the recording");
        }
        recording.setEndedAt(LocalDateTime.now());
        return meetingRecordingRepository.save(recording);
    }

    @Override
    public List<RecordingResponse> getHostRecordings(String userEmail) {

        List<MeetingRecording> recordings = meetingRecordingRepository.findByHostEmailOrderByCreatedAtDesc(userEmail);
        List<RecordingResponse> responses = new ArrayList<>();
        for (MeetingRecording recording : recordings) {
            RecordingResponse response = new RecordingResponse(
                    recording.getId(),
                    recording.getMeetingId(),
                    recording.getTitle(),
                    recording.getFileName(),
                    recording.getStartedAt(),
                    recording.getEndedAt(),
                    recording.getCreatedAt()
            );
            responses.add(response);
        }
        return responses;
    }

    @Override
    public MeetingRecording uploadRecording(Long recordingId, String userEmail, MultipartFile file) {
        MeetingRecording recording = meetingRecordingRepository.findById(recordingId)
                .orElseThrow(() -> new RuntimeException("Recording not found: " + recordingId));

        if (!recording.getHostEmail().equalsIgnoreCase(userEmail)) {
            throw new RuntimeException("Only the host can upload the recording");
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Recording file is empty");
        }

        try {
            Path storageDirectory = Paths.get(recordingStoragePath);
            Files.createDirectories(storageDirectory);
            String fileName = recordingId + "_" + file.getOriginalFilename();
            Path filePath = storageDirectory.resolve(fileName);

            System.out.println();
            System.out.println("==========================================");
            System.out.println("        RECORDING UPLOAD RECEIVED");
            System.out.println("==========================================");
            System.out.println("Recording ID  : " + recordingId);
            System.out.println("File name     : " + file.getOriginalFilename());
            System.out.println("Content type  : " + file.getContentType());
            System.out.println("File size     : " + file.getSize() + " bytes");
            System.out.println("Meeting ID    : " + recording.getMeetingId());
            System.out.println("Started at    : " + recording.getStartedAt());
            System.out.println("Ended at      : " + recording.getEndedAt());
            System.out.println("==========================================");
            System.out.println();

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(
                        inputStream,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            System.out.println("Recording saved successfully.");
            System.out.println("Saved path : " + filePath.toAbsolutePath());
            System.out.println("Saved size : " + Files.size(filePath) + " bytes");
            System.out.println();

            recording.setFileName(fileName);
            recording.setFilePath(filePath.toString());
            return meetingRecordingRepository.save(recording);
        }
        catch (IOException e) {
            throw new RuntimeException("Failed to save recording file", e);
        }
    }

    @Override
    public Resource getRecordingFile(Long recordingId, String userEmail) {

        MeetingRecording recording = meetingRecordingRepository.findById(recordingId)
                .orElseThrow(() -> new RuntimeException("Recording not found: " + recordingId));

        if (!recording.getHostEmail().equalsIgnoreCase(userEmail)) {
            throw new RuntimeException("You are not authorized to access this recording");
        }
        Path filePath = Paths.get(recording.getFilePath());
        Resource resource = new FileSystemResource(filePath);
        if (!resource.exists()) {
            throw new RuntimeException("Recording file not found");
        }
        return resource;
    }

    @Override
    public void shareRecording(Long recordingId, String hostEmail, List<String> recipientEmails) {
        MeetingRecording recording = meetingRecordingRepository.findById(recordingId)
                .orElseThrow(() -> new RuntimeException("Recording not found: " + recordingId));

        if (!recording.getHostEmail().equalsIgnoreCase(hostEmail)) {
            throw new RuntimeException("Only the host can share the recording");
        }

        if (recipientEmails == null || recipientEmails.isEmpty()) {
            throw new RuntimeException("At least one recipient email is required");
        }

        for (String recipientEmail : recipientEmails) {
            User recipient = userRepository.findByEmail(recipientEmail)
                    .orElseThrow(() -> new RuntimeException("User not found: " + recipientEmail));

            RecordingShare recordingShare = new RecordingShare();
            recordingShare.setRecordingId(recordingId);
            recordingShare.setRecipientEmail(recipient.getEmail());
            recordingShare.setSharedBy(hostEmail);
            recordingShare.setSharedAt(LocalDateTime.now());
            recordingShareRepository.save(recordingShare);
        }
    }

}
