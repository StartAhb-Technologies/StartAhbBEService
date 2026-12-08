package startup.backend.meetinglanding.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
import startup.backend.meetinglanding.entity.MeetingParticipants;
import startup.backend.meetinglanding.entity.NewMeeting;

import java.sql.Date;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UpcomingMeetingsRepository extends JpaRepository<NewMeeting, Long> {

    @Query("""
    SELECT m
    FROM NewMeeting m
    WHERE
            (
                    m.hostEmail = :userEmail
                            OR EXISTS (
                            SELECT 1
                            FROM MeetingParticipants mp
                            WHERE mp.meetingId = m.meetingId
                            AND mp.email = :userEmail
            )
        )
    AND
            (
                    m.date > :currentDate
                            OR (m.date = :currentDate AND m.endTime > :currentTime)
        )
    ORDER BY m.date ASC, m.startTime ASC
""")
    List<NewMeeting> findUpcomingMeetings(
            @Param("currentDate") Date currentDate,
            @Param("currentTime") LocalTime currentTime,
            @Param("userEmail") String userEmail
    );
    @Query("""
    SELECT m
    FROM NewMeeting m
            WHERE
    m.hostEmail = :userEmail
    OR EXISTS (
            SELECT 1
                    FROM MeetingParticipants mp
                    WHERE mp.meetingId = m.meetingId
                    AND mp.email = :userEmail
    )
    ORDER BY m.date ASC, m.startTime ASC
""")
    List<NewMeeting> findCalendarMeetings(
            @Param("userEmail") String userEmail
    );
    Optional<NewMeeting> findByMeetingId(String  meetingId);
}




//package startup.backend.meetinglanding.repository;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
//import startup.backend.meetinglanding.entity.MeetingParticipants;
//import startup.backend.meetinglanding.entity.NewMeeting;
//
//import java.sql.Date;
//import java.time.LocalTime;
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface UpcomingMeetingsRepository extends JpaRepository<NewMeeting, Long> {
//
//    @Query("""
//        SELECT m
//        FROM NewMeeting m
//        WHERE m.date > :currentDate
//        OR (m.date = :currentDate AND m.endTime > :currentTime)
//        ORDER BY m.date ASC, m.startTime ASC
//    """)
//    List<NewMeeting> findUpcomingMeetings(
//            @Param("currentDate") Date currentDate,
//            @Param("currentTime") LocalTime currentTime
//    );
//
//    Optional<NewMeeting> findByMeetingId(String  meetingId);
//}