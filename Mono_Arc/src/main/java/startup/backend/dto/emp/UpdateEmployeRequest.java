package startup.backend.dto.emp;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UpdateEmployeRequest {

    private String mobile_no; // may need to some kind of validation here to confirm from mobile through some codes

    private String bio;

    private String location;

    private String status;

    // emp specific

    private String firstname;

    private String LastName;

    private String department;

    private String designation;
}
