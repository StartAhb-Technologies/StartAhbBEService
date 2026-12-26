package startup.backend.meetinglanding.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.AuthUserDto;
import startup.backend.meetinglanding.dto.AuthUsersResponse;
import startup.backend.meetinglanding.feign.AuthUsers;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthUserServiceImpl implements AuthUserService {

    private final AuthUsers authUsers;

    @Override
    public ResponseEntity<List<AuthUserDto>> getAllUsers() {

        AuthUsersResponse response = authUsers.getAllUsers().getBody();
        List<AuthUserDto> users = response.getData()
                .stream()
                .map(user -> new AuthUserDto(
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail()
                ))
                .toList();

        return ResponseEntity.ok(users);
    }
}