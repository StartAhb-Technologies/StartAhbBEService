package com.startahb.crm.leave.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

@FeignClient(name = "startup-authentication-service", url = "http://localhost:8080/auth")
public interface AuthClient {

    @GetMapping("/user/{id}")
    Map<String, Object> getUserById(@PathVariable("id") Long id);

    @GetMapping("/managers")
    List<Map<String, Object>> getManagers();
}