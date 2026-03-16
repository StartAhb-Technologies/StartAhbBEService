package startup.backend.dto.emp;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class EmployeeRequest {


    @NotNull(message = "Username is required")
    @NotEmpty(message = "Username cannot be empty")
    private String username;
    @NotNull(message = "Email is required")
    @NotEmpty(message = "Email cannot be empty")
    private String email;
    @NotNull(message = "Password is required")
    @NotEmpty(message = "Password cannot be empty")
    private String password;

    @NotNull(message = "Mobile number is required")
    @NotEmpty(message = "Mobile number cannot be empty")
    private String mobile_no;

    private String bio;
    private String location;

    private Set<String> role;

    public Set<String> getRole() {
        return (role != null) ? role : new HashSet<>();
    }


    // emp specific

    private String firstname;

    private String LastName;

    private String department;

    private String designation;

    // private Long OrgId;
}
