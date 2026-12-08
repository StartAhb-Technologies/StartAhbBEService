package startup.backend.meetinglanding.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "meeting_details")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NewMeeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    @Column(name ="date", nullable = false)
    private Date date;

    @Column(name = "start_time", nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
    private LocalTime endTime;

    @Column(name = "duration", nullable = false)
    private String duration;

    @Column(name = "host_email", nullable = false)
    private String hostEmail;

    @Column(name = "meeting_id", nullable = false, unique = true)
    private String meetingId;

    @PrePersist
    private void generateNewMeetingId() {
        meetingId =  UUID.randomUUID().toString();
    }
}