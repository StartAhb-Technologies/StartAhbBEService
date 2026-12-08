package startup.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.client.AuthServiceClient;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.UserResponse;

import java.util.List;

@RestController
@RequestMapping("/ticket-tasks/users")
@RequiredArgsConstructor
public class TeamController {

    private final AuthServiceClient authServiceClient;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers()
    {
        ApiResponse<List<UserResponse>> response=authServiceClient.getAllUsers();
        return ResponseEntity.ok(response.getData());
    }
    @PostMapping("/searchByName")
    public ResponseEntity<List<UserResponse>> getUsersByName(@RequestParam String name){
        ApiResponse<List<UserResponse>> response = authServiceClient.getUsersByName(name);
        return ResponseEntity.ok(response.getData());
    }

    @PostMapping("/searchByEmail")
    public ResponseEntity<List<UserResponse>> getUsersByEmail(@RequestParam String email)
    {
        ApiResponse<List<UserResponse>> response=authServiceClient.getUsersByEmail(email);
        return ResponseEntity.ok(response.getData());
    }
}