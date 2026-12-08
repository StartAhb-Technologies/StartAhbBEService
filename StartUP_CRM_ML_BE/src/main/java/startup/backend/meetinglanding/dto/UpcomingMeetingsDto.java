package startup.backend.meetinglanding.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpcomingMeetingsDto {
    private String title;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate date;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
    private LocalTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
    private LocalTime endTime;
    private String meetingId;
    private String hostEmail;
}




//package startup.backend.meetinglanding.dto;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//
//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//public class UpcomingMeetingsDto {
//    private String title;
//
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
//    private LocalDate date;
//
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
//    private LocalTime startTime;
//
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "hh:mm a", locale ="en")
//    private LocalTime endTime;
//    private String meetingId;
//    private String hostEmail;
//}