package startup.backend.meetinglanding.service;

import static ch.qos.logback.core.util.StringUtil.isNullOrEmpty;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import startup.backend.meetinglanding.dto.LogoutRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import startup.backend.meetinglanding.dto.ApiResponse;
import startup.backend.meetinglanding.dto.LoginRequest;
import startup.backend.meetinglanding.dto.SignupRequest;
import startup.backend.meetinglanding.entity.GoogleUser;
import startup.backend.meetinglanding.entity.RefreshToken;
import startup.backend.meetinglanding.entity.Role;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.enums.RoleName;
import startup.backend.meetinglanding.exception.CustomException;
import startup.backend.meetinglanding.repository.RoleRepository;
import startup.backend.meetinglanding.repository.UserRepository;
import startup.backend.meetinglanding.util.JwtTokenUtil;
import startup.backend.meetinglanding.util.MessageConstant;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RefreshTokenServiceImpl refreshTokenServiceImpl;

    @Override
    public ApiResponse<Map<String, String>> registerUser(SignupRequest signupRequest) {
        log.info("Initiating user registration process for username: {}", signupRequest.getUsername());

        // Duplicate checks
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new CustomException(MessageConstant.EMAIL_IS_ALREADY_IN_USE);
        }
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new CustomException(MessageConstant.USERNAME_ALREADY_IN_USE);
        }
        if (userRepository.existsByMobileNo(signupRequest.getMobile_no())) {
            throw new CustomException(MessageConstant.MOBILENO_IS_ALREADY_IN_USE);
        }

        // Create user
        User user = new User();
        user.setFirstName(signupRequest.getFirstName());
        user.setLastName(signupRequest.getLastName());
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        user.setMobileNo(signupRequest.getMobile_no());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setLocation(signupRequest.getLocation());
        user.setBio(signupRequest.getBio());
        user.setCreatedAt(signupRequest.getCreatedAt());

        Set<Role> userRoles = resolveRoles(signupRequest);
        user.setRoles(userRoles);

        try {
            if (signupRequest.getProfileImage() != null && !signupRequest.getProfileImage().isEmpty()) {
                user.setProfileImage(signupRequest.getProfileImage().getBytes());
            }
        } catch (IOException e) {
            throw new CustomException("Failed to process profile image.");
        }

        userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());

        Map<String, String> tokens = generateTokens(user);
        return ApiResponse.successWithTokens(MessageConstant.USER_REGISTERED_SUCCESSFULLY, tokens, HttpStatus.CREATED.value());
    }

    private Set<Role> resolveRoles(SignupRequest signupRequest) {
        log.debug("Resolving roles for user: {}", signupRequest.getUsername());

        Set<Role> roles = Optional.ofNullable(signupRequest.getRole())
                .orElse(Collections.emptySet())
                .stream()
                .map(roleName -> {
                    RoleName roleEnum;
                    try {
                        roleEnum = RoleName.valueOf(roleName.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        throw new CustomException(MessageConstant.INVALID_ROLE + ": " + roleName);
                    }
                    return roleRepository.findByName(roleEnum)
                            .orElseGet(() -> createRoleIfNotFound(roleEnum));
                })
                .collect(Collectors.toSet());

        if (roles.isEmpty()) {
            log.warn("No roles provided. Assigning default ROLE_USER.");
            Role defaultRole = roleRepository.findByName(RoleName.ROLE_USER)
                    .orElseGet(() -> createRoleIfNotFound(RoleName.ROLE_USER));
            roles = Set.of(defaultRole);
        }

        return roles;
    }

    private Role createRoleIfNotFound(RoleName roleName) {
        log.info("Role '{}' not found. Creating default role.", roleName);
        Role newRole = new Role();
        newRole.setName(roleName);
        return roleRepository.save(newRole);
    }

    @Override
    public ApiResponse<Map<String, String>> authenticateUser(LoginRequest loginRequest) {
        String identifier = Optional.ofNullable(loginRequest.getUsername())
                .orElse(Optional.ofNullable(loginRequest.getEmail())
                        .orElse(loginRequest.getMobile_no()));

        if (isNullOrEmpty(identifier)) {
            throw new CustomException(MessageConstant.INVALID_USERNAME_OR_PASSWORD, HttpStatus.BAD_REQUEST, "INVALID_CREDENTIALS");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, loginRequest.getPassword())
            );

            User user = userRepository.findByUsername(authentication.getName())
                    .or(() -> userRepository.findByEmail(authentication.getName()))
                    .or(() -> userRepository.findByMobileNo(authentication.getName()))
                    .orElseThrow(() -> new CustomException(MessageConstant.INVALID_USERNAME_OR_PASSWORD, HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

            Map<String, String> tokens = generateTokens(user);
            tokens.put("role", user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .findFirst().orElse("ROLE_USER"));

            return ApiResponse.successWithTokens("Authentication successful", tokens, HttpStatus.OK.value());
        } catch (BadCredentialsException e) {
            throw new CustomException(MessageConstant.INVALID_USERNAME_EMAIL_MOBILE, HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        } catch (Exception ex) {
            throw new CustomException(MessageConstant.AUTHENTICATION_FAILED_DUE_TO_SERVER_ERROR_TRY_AGAIN_LATER, HttpStatus.INTERNAL_SERVER_ERROR, "AUTH_ERROR");
        }
    }

    @Override
    public ApiResponse<Map<String, String>> refreshAccessToken(String refreshToken) {
        if (Objects.isNull(refreshToken) || refreshToken.trim().isEmpty()) {
            throw new CustomException(MessageConstant.REFRESH_TOKEN_CANNOT_BE_NULL_OR_EMPTY);
        }

        RefreshToken token = refreshTokenServiceImpl.findByToken(refreshToken)
                .orElseThrow(() -> new CustomException(MessageConstant.REFRESH_TOKEN_INVALID));

        if (refreshTokenServiceImpl.isRevoked(token)) {
            throw new CustomException(MessageConstant.REFRESH_TOKEN_IS_REVOKED_PLEASE_LOGIN_AGAIN);
        }

        if (refreshTokenServiceImpl.isExpired(token)) {
            throw new CustomException(MessageConstant.REFRESH_TOKEN_IS_EXPIRED_PLEASE_LOGIN_AGAIN);
        }

        refreshTokenServiceImpl.revokeToken(refreshToken);
        User user = token.getUser();
        Map<String, String> tokens = generateTokens(user);

        return ApiResponse.successWithTokens(MessageConstant.ACCESS_TOKEN_REFRESHED_SUCESSFULLY, tokens, HttpStatus.OK.value());
    }

    private Map<String, String> generateTokens(User user) {
        String accessToken = jwtTokenUtil.generateToken(user.getUsername(), user.getUserId(), user.getRoles());
        String refreshToken = refreshTokenServiceImpl.createRefreshToken(user).getToken();

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);

        return tokens;
    }

    @Override
    public ApiResponse<Map<String, String>> logoutUser(LogoutRequest logoutRequest) {
        String token = logoutRequest.getToken();

        if (token == null || token.isEmpty()) {
            throw new CustomException("Token is required for logout", HttpStatus.BAD_REQUEST, "INVALID_LOGOUT_REQUEST");
        }
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logout successful");

        return ApiResponse.success("User logged out successfully", response, HttpStatus.OK.value());
    }

}