package startup.backend.dto.emp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmployeeResponse {

    private Long id;

    private String firstname;

    private String LastName;

    private String department;

    private String designation;
}
