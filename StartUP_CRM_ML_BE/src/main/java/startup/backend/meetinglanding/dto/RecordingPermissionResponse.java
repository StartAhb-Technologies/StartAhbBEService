package startup.backend.meetinglanding.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordingPermissionResponse {

    private String meetingId;
    private String role;
    private boolean canRecord;
    private String storage;
}
