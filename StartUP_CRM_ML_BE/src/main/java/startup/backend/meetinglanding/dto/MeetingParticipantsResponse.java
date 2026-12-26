package startup.backend.meetinglanding.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingParticipantsResponse {

    private List<MeetingRoomPersonResponse> joined;
    private List<MeetingRoomPersonResponse> notJoined;

}