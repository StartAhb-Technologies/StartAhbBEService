package startup.backend.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import startup.backend.dto.ApiResponse;

import java.util.Map;

@FeignClient(name = "startup-organization-service",url = "http://localhost:8083/org")
public interface OrganizationFeignClient {

    @GetMapping()
    public ResponseEntity<ApiResponse<Map<String,Long>>> getOrganizationId();

}
