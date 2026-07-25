package com.example.Start_up_crm_client_service.feign;

import com.example.Start_up_crm_client_service.dto.ClientHrLoginRequest;
import com.example.Start_up_crm_client_service.dto.ClientHrResponse;
import com.example.Start_up_crm_client_service.dto.ClientLoginRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeResponse;
import com.example.Start_up_crm_client_service.dto.GenerateTokenRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "startup-authentication-service")
public interface AuthServiceClient {

    @PostMapping("/auth/generate-token")
    Map<String, String> generateToken(
            @RequestBody GenerateTokenRequest request
    );

    @PostMapping("/auth/login-client")
    Map<String, String> loginClient(
            @RequestBody ClientLoginRequest request
    );

    @PostMapping("/auth/login-hr")
    ClientHrResponse<Map<String, String>> loginHr(
            @RequestBody ClientHrLoginRequest request
    );

    @PostMapping("/auth/hr/email")
    ClientHrResponse<Map<String, String>> getHrByEmail(
            @RequestBody Map<String, String> request
    );

    @GetMapping("/auth/users/email/{email}")
    UserDto getUserByEmail(@PathVariable String email);

}
    @GetMapping("/employees/email/{email}")
    EmployeeResponse getEmployeeByEmail(
            @PathVariable("email") String email
    );
}
