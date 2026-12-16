package com.startahb.crm.tracking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

@FeignClient(name = "startup-authentication-service")
public interface AuthClient {

    //there was wrong url present here
    @GetMapping("/api/v1/users/{id}")
    Map<String, Object> getUserById(@PathVariable("id") Long id);

    @GetMapping("/managers")
    List<Map<String, Object>> getManagers();
}