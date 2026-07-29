package startup.backend.meetinglanding.dto;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    @NotNull(message = "FirstName is required")
    @NotEmpty(message = "FirstName cannot be empty")
    private String firstName;
    @NotNull(message = "LastName is required")
    @NotEmpty(message = "LastName cannot be empty")
    private String lastName;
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
    private LocalDateTime createdAt;
    private Set<String> role;


    @JsonIgnore
    private MultipartFile profileImage;


    public Set<String> getRole() {
        return (role != null) ? role : new HashSet<>();
    }
}
