package startup.backend.meetinglanding.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.codec.language.bm.Rule;
import startup.backend.meetinglanding.entity.MeetingParticipants;

import java.sql.Date;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Data
public class ScheduleMeetingRequest {
    private String title;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Date date;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
    private LocalTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
    private LocalTime endTime;

    private String duration;
    private List<String> participants;
}
