package startup.backend.meetinglanding.service;

import java.util.Map;

import startup.backend.meetinglanding.dto.ApiResponse;
import startup.backend.meetinglanding.dto.LoginRequest;
import startup.backend.meetinglanding.dto.LogoutRequest;
import startup.backend.meetinglanding.dto.SignupRequest;

public interface AuthService {
    ApiResponse<Map<String, String>> registerUser(SignupRequest signupRequest);
    ApiResponse<Map<String, String>> authenticateUser(LoginRequest loginRequest);
    ApiResponse<Map<String, String>> refreshAccessToken(String refreshToken);
    ApiResponse<Map<String, String>> logoutUser(LogoutRequest logoutRequest);

}
