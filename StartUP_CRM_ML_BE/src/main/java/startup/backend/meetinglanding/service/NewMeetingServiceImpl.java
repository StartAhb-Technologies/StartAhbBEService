package startup.backend.meetinglanding.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import startup.backend.meetinglanding.dto.MeetingInvitationEvent;
import startup.backend.meetinglanding.dto.NotificationEvent;
import startup.backend.meetinglanding.dto.ScheduleMeetingRequest;
import startup.backend.meetinglanding.entity.MeetingParticipants;
import startup.backend.meetinglanding.entity.NewMeeting;
import startup.backend.meetinglanding.kafka.MeetingInvitationProducer;
import startup.backend.meetinglanding.kafka.NotificationProducer;
import startup.backend.meetinglanding.repository.MeetingParticipantsRepository;
import startup.backend.meetinglanding.repository.NewMeetingRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NewMeetingServiceImpl implements NewMeetingService{

    @Autowired
    private NewMeetingRepository newMeetingRepository;
    @Autowired
    private MeetingParticipantsRepository meetingParticipantsRepository;
    @Autowired
    private MeetingInvitationProducer meetingInvitationProducer;
    @Autowired
    private NotificationProducer notificationProducer;

    @Override
    public NewMeeting scheduleNewMeeting(ScheduleMeetingRequest scheduleMeetingRequest, String userEmail) {

        LocalDateTime currentDateTime = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));
        LocalDate meetingDate = scheduleMeetingRequest.getDate().toLocalDate();
        LocalTime startTime = scheduleMeetingRequest.getStartTime();
        LocalTime endTime = scheduleMeetingRequest.getEndTime();
        LocalDateTime meetingStartDateTime = LocalDateTime.of(meetingDate, startTime);
        LocalDateTime meetingEndDateTime = LocalDateTime.of(meetingDate, endTime);

        if (!meetingStartDateTime.isAfter(currentDateTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meeting start date and time must be in the future");
        }
        if(!meetingEndDateTime.isAfter(meetingStartDateTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        if(scheduleMeetingRequest.getParticipants() == null || scheduleMeetingRequest.getParticipants().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atleast one participant is required");
        }

        NewMeeting meeting = new NewMeeting();

        meeting.setTitle(scheduleMeetingRequest.getTitle());
        meeting.setDate(scheduleMeetingRequest.getDate());
        meeting.setStartTime(scheduleMeetingRequest.getStartTime());
        meeting.setEndTime(scheduleMeetingRequest.getEndTime());
        meeting.setDuration(scheduleMeetingRequest.getDuration());
        meeting.setHostEmail(userEmail);
        NewMeeting savedMeeting = newMeetingRepository.save(meeting);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        for(String email : scheduleMeetingRequest.getParticipants()) {
            MeetingParticipants meetingParticipants = new MeetingParticipants();
            meetingParticipants.setMeetingId(savedMeeting.getMeetingId());
            meetingParticipants.setEmail(email);
            meetingParticipantsRepository.save(meetingParticipants);
            MeetingInvitationEvent event = new MeetingInvitationEvent(
                    savedMeeting.getTitle(),
                    email,
                    savedMeeting.getMeetingId(),
                    savedMeeting.getDate().toLocalDate().format(dateFormatter),
                    savedMeeting.getStartTime().format(timeFormatter),
                    savedMeeting.getEndTime().format(timeFormatter),
                    savedMeeting.getDuration()
            );
            meetingInvitationProducer.sendMeetingInvitation(event);

            String formattedDate = savedMeeting.getDate().toLocalDate().format(dateFormatter);
            String formattedTime = savedMeeting.getStartTime().format(timeFormatter);
            NotificationEvent notificationEvent = new NotificationEvent(
                    email,
                    "Meeting scheduled: " +
                    savedMeeting.getTitle() +
                    " on " +
                     formattedDate +
                    " at " +
                    formattedTime,
                    savedMeeting.getMeetingId()
            );
            notificationProducer.sendNotification(notificationEvent);
        }
        return savedMeeting;
    }

    @Override
    public List<NewMeeting> getMeetings() {
        return newMeetingRepository.findAll();
    }
}