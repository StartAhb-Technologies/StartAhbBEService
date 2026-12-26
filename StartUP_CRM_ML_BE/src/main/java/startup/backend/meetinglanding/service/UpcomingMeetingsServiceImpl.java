package startup.backend.meetinglanding.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
import startup.backend.meetinglanding.entity.MeetingParticipants;
import startup.backend.meetinglanding.entity.NewMeeting;
import startup.backend.meetinglanding.repository.MeetingParticipantsRepository;
import startup.backend.meetinglanding.repository.UpcomingMeetingsRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class UpcomingMeetingsServiceImpl implements UpcomingMeetingsService{

    @Autowired
    private UpcomingMeetingsRepository upcomingMeetingsRepository;
    @Autowired
    private MeetingParticipantsRepository meetingParticipantsRepository;

    @Override
    public List<UpcomingMeetingsDto> getUpcomingMeetings(String userEmail) {
        Date currentDate = Date.valueOf(LocalDate.now());
        LocalTime currentTime = LocalTime.now();

        List<NewMeeting> newMeeting =
                upcomingMeetingsRepository.findUpcomingMeetings(
                        currentDate,
                        currentTime,
                        userEmail
                );

        return newMeeting.stream()
                .map(meeting -> new UpcomingMeetingsDto(
                        meeting.getTitle(),
                        meeting.getDate().toLocalDate(),
                        meeting.getStartTime(),
                        meeting.getEndTime(),
                        meeting.getMeetingId(),
                        meeting.getHostEmail()
                ))
                .toList();
    }
    @Override
    public List<UpcomingMeetingsDto> getCalendarMeetings(String userEmail) {

        List<NewMeeting> meetings =
                upcomingMeetingsRepository.findCalendarMeetings(userEmail);

        return meetings.stream()
                .map(meeting -> new UpcomingMeetingsDto(
                        meeting.getTitle(),
                        meeting.getDate().toLocalDate(),
                        meeting.getStartTime(),
                        meeting.getEndTime(),
                        meeting.getMeetingId(),
                        meeting.getHostEmail()
                ))
                .toList();
    }
    @Override
    public NewMeeting updateMeeting(String meetingId, NewMeeting updatedMeeting, String userEmail) {

        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
                .orElseThrow(() ->  new RuntimeException("Meeting not found"));
        if(!meeting.getHostEmail().equals(userEmail)){
            throw new RuntimeException("Only host can update the meeting");
        }
        meeting.setTitle(updatedMeeting.getTitle());
        meeting.setDate(updatedMeeting.getDate());
        meeting.setStartTime(updatedMeeting.getStartTime());
        meeting.setEndTime(updatedMeeting.getEndTime());
        meeting.setDuration(updatedMeeting.getDuration());
        return upcomingMeetingsRepository.save(meeting);
    }

    @Override
    public List<MeetingParticipants> getParticipants(String meetingId, String userEmail) {

        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));
        if (!meeting.getHostEmail().equalsIgnoreCase(userEmail)) {
            throw new RuntimeException("Only host can view the participants");
        }
        return meetingParticipantsRepository.findByMeetingId(meetingId);
    }

    @Override
    public List<MeetingParticipants> addParticipants(String meetingId, List<String> participantEmails, String userEmail) {

        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
                .orElseThrow(() ->   new RuntimeException("Meeting not found"));
        if(!meeting.getHostEmail().equalsIgnoreCase(userEmail)){
            throw new RuntimeException("Only host can add the participants");
        }
        List<MeetingParticipants> participants = participantEmails.stream()
                .map(email -> {
                    MeetingParticipants participant = new MeetingParticipants();
                    participant.setMeetingId(meetingId);
                    participant.setEmail(email);
                    return participant;
                })
                .toList();
        return meetingParticipantsRepository.saveAll(participants);
    }

    @Override
    public void removeParticipants(String meetingId, List<String> participantEmail, String userEmail) {

        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));
        if(!meeting.getHostEmail().equalsIgnoreCase(userEmail)){
            throw new RuntimeException("Only host can remove the participants");
        }
        meetingParticipantsRepository.deleteByMeetingIdAndEmailIn(meetingId, participantEmail);
    }

    @Override
    public void deleteMeeting(String meetingId, String userEmail) {
        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
                .orElseThrow(() ->  new RuntimeException("Meeting not found"));
        if(!meeting.getHostEmail().equals(userEmail)){
            throw new RuntimeException("Only host can delete the meeting");
        }
        meetingParticipantsRepository.deleteByMeetingId(meetingId);
        upcomingMeetingsRepository.delete(meeting);
    }
}





//package startup.backend.meetinglanding.service;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
//import startup.backend.meetinglanding.entity.MeetingParticipants;
//import startup.backend.meetinglanding.entity.NewMeeting;
//import startup.backend.meetinglanding.repository.MeetingParticipantsRepository;
//import startup.backend.meetinglanding.repository.UpcomingMeetingsRepository;
//
//import java.sql.Date;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.util.List;
//
//@Service
//public class UpcomingMeetingsServiceImpl implements UpcomingMeetingsService{
//
//    @Autowired
//    private UpcomingMeetingsRepository upcomingMeetingsRepository;
//    @Autowired
//    private MeetingParticipantsRepository meetingParticipantsRepository;
//
//    @Override
//    public List<UpcomingMeetingsDto> getUpcomingMeetings() {
//        Date currentDate = Date.valueOf(LocalDate.now());
//        LocalTime currentTime = LocalTime.now();
//        List<NewMeeting> newMeeting = upcomingMeetingsRepository.findUpcomingMeetings(currentDate, currentTime);
//        return newMeeting.stream()
//                .map(meeting -> new UpcomingMeetingsDto(
//                        meeting.getTitle(),
//                        meeting.getDate().toLocalDate(),
//                        meeting.getStartTime(),
//                        meeting.getEndTime(),
//                        meeting.getMeetingId(),
//                        meeting.getHostEmail()
//        ))
//                .toList();
//    }
//    @Override
//    public List<UpcomingMeetingsDto> getCalendarMeetings() {
//
//        List<NewMeeting> meetings =
//                upcomingMeetingsRepository.findAll();
//
//        return meetings.stream()
//                .map(meeting -> new UpcomingMeetingsDto(
//                        meeting.getTitle(),
//                        meeting.getDate().toLocalDate(),
//                        meeting.getStartTime(),
//                        meeting.getEndTime(),
//                        meeting.getMeetingId(),
//                        meeting.getHostEmail()
//                ))
//                .toList();
//    }
//    @Override
//    public NewMeeting updateMeeting(String meetingId, NewMeeting updatedMeeting, String userEmail) {
//
//        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
//                .orElseThrow(() ->  new RuntimeException("Meeting not found"));
//        if(!meeting.getHostEmail().equals(userEmail)){
//            throw new RuntimeException("Only host can update the meeting");
//        }
//        meeting.setTitle(updatedMeeting.getTitle());
//        meeting.setDate(updatedMeeting.getDate());
//        meeting.setStartTime(updatedMeeting.getStartTime());
//        meeting.setEndTime(updatedMeeting.getEndTime());
//        meeting.setDuration(updatedMeeting.getDuration());
//        return upcomingMeetingsRepository.save(meeting);
//    }
//
//    @Override
//    public List<MeetingParticipants> getParticipants(String meetingId, String userEmail) {
//
//        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
//                .orElseThrow(() -> new RuntimeException("Meeting not found"));
//        if (!meeting.getHostEmail().equalsIgnoreCase(userEmail)) {
//            throw new RuntimeException("Only host can view the participants");
//        }
//        return meetingParticipantsRepository.findByMeetingId(meetingId);
//    }
//
//    @Override
//    public List<MeetingParticipants> addParticipants(String meetingId, List<String> participantEmails, String userEmail) {
//
//        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
//                .orElseThrow(() ->   new RuntimeException("Meeting not found"));
//        if(!meeting.getHostEmail().equalsIgnoreCase(userEmail)){
//            throw new RuntimeException("Only host can add the participants");
//        }
//        List<MeetingParticipants> participants = participantEmails.stream()
//                .map(email -> {
//                    MeetingParticipants participant = new MeetingParticipants();
//                    participant.setMeetingId(meetingId);
//                    participant.setEmail(email);
//                    return participant;
//                })
//                .toList();
//        return meetingParticipantsRepository.saveAll(participants);
//    }
//
//    @Override
//    public void removeParticipants(String meetingId, List<String> participantEmail, String userEmail) {
//
//        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
//                .orElseThrow(() -> new RuntimeException("Meeting not found"));
//        if(!meeting.getHostEmail().equalsIgnoreCase(userEmail)){
//            throw new RuntimeException("Only host can remove the participants");
//        }
//        meetingParticipantsRepository.deleteByMeetingIdAndEmailIn(meetingId, participantEmail);
//    }
//
//    @Override
//    public void deleteMeeting(String meetingId, String userEmail) {
//        NewMeeting meeting = upcomingMeetingsRepository.findByMeetingId(meetingId)
//                .orElseThrow(() ->  new RuntimeException("Meeting not found"));
//        if(!meeting.getHostEmail().equals(userEmail)){
//            throw new RuntimeException("Only host can delete the meeting");
//        }
//        meetingParticipantsRepository.deleteByMeetingId(meetingId);
//        upcomingMeetingsRepository.delete(meeting);
//    }
//}
