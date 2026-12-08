package startup.backend.meetinglanding.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import startup.backend.meetinglanding.config.FeignConfig;
import startup.backend.meetinglanding.dto.ApiResponse;
import startup.backend.meetinglanding.dto.AuthUserDto;
import startup.backend.meetinglanding.dto.AuthUsersResponse;

import java.util.List;

@FeignClient(
        name = "startup-authentication-service",
        url = "http://localhost:8080/api/v1/users",
        configuration = FeignConfig.class
)
public interface AuthUsers {

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<AuthUsersResponse> getAllUsers();
}
