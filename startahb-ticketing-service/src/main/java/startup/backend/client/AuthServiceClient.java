package startup.backend.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import startup.backend.config.FeignClientConfig;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.UserResponse;

import java.util.List;

@FeignClient(
        name = "STARTUP-AUTHENTICATION-SERVICE",
        configuration = FeignClientConfig.class
)
public interface AuthServiceClient {

    @GetMapping("/api/v1/users/{id}")
    ApiResponse<UserResponse> getUserById(@PathVariable("id") Long id);

    // ✅ NEW
    @GetMapping("/api/v1/users")
    ApiResponse<List<UserResponse>> getAllUsers();

    @PostMapping("/api/v1/users/name")
    ApiResponse<List<UserResponse>> getUsersByName(@RequestParam String firstName);


    @PostMapping("/api/v1/users/email")
    ApiResponse<List<UserResponse>> getUsersByEmail(@RequestParam String email);


}