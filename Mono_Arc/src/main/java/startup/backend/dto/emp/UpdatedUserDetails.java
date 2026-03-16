package startup.backend.dto.emp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdatedUserDetails {

    private String mobileNo;

    private String bio;

    private String location;

    private String status;  // TODO : need to update to Online once logged in

}
