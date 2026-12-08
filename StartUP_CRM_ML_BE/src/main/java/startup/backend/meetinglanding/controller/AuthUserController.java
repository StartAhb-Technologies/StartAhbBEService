package startup.backend.meetinglanding.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import startup.backend.meetinglanding.dto.AuthUserDto;
import startup.backend.meetinglanding.service.AuthUserService;

import java.util.List;

@RestController
@RequestMapping("/api/meeting")
public class AuthUserController {

    @Autowired
    private AuthUserService authUserService;

    @GetMapping("/users")
    public ResponseEntity<List<AuthUserDto>> getAllUsers() {
        return authUserService.getAllUsers();
    }
}