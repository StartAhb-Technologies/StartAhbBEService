package startup.backend.meetinglanding.service;

import org.springframework.http.ResponseEntity;
import startup.backend.meetinglanding.dto.ApiResponse;
import startup.backend.meetinglanding.dto.AuthUserDto;

import java.util.List;

public interface AuthUserService {
    public ResponseEntity<List<AuthUserDto>> getAllUsers();
}
