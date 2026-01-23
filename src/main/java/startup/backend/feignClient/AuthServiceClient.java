package startup.backend.feignClient;

 import org.springframework.cloud.openfeign.FeignClient;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
 import startup.backend.config.FeignClientInterceptor;
 import startup.backend.dto.ApiResponse;
import startup.backend.dto.SignupRequest;
 import startup.backend.dto.emp.UpdatedUserDetails;


 import java.util.Map;

@FeignClient(name="startup-authentication-service",configuration = FeignClientInterceptor.class, url = "http://localhost:8082/")
public interface AuthServiceClient {

    @PostMapping("auth/register")
    ResponseEntity<ApiResponse<Map<String, String>>> registerUser(@RequestBody SignupRequest signupRequest);

    @PutMapping(path = "api/v1/users/{userId}")
    ResponseEntity<ApiResponse<Void>> updateUserDetails(@PathVariable Long userId, @RequestBody UpdatedUserDetails updatedUserDetails);

    @DeleteMapping("api/v1/users/{id}")
    ResponseEntity<ApiResponse<Void>> deleteUserById(@PathVariable Long id);


    @GetMapping(path = "/is-exist")
    ResponseEntity<Boolean> isUserExist(@RequestParam("userId") Long userId) ;
    
    @GetMapping(path = "/api/v1/users/{userId}")
    ResponseEntity<ApiResponse<Map<String, Object>>> getUserById(@PathVariable Long userId);
}
 //TODO: need to implement api consumption from user service using feign clients instead of restTemplate
