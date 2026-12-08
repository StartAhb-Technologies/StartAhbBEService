package startup.backend.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TaskLifecycleException.class)
    public ResponseEntity<Map<String, Object>> handleTaskLifecycleException(TaskLifecycleException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), ex.getErrorType().name());
    }

    /**
     * NEW — the new Space/Board membership checks (SpaceService.assertIsMember,
     * BoardService.createBoard's membership check) throw this. Without a
     * dedicated handler, it would fall through to the generic
     * RuntimeException handler below and incorrectly return 500 instead
     * of 403 for what is genuinely a permission problem, not a server error.
     * Spring resolves @ExceptionHandler by most-specific type match, so this
     * takes priority over the RuntimeException handler for this exception type.
     */
    @ExceptionHandler(CustomAccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(CustomAccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), "FORBIDDEN");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Unexpected error";

        if (message.toLowerCase().contains("token") || message.toLowerCase().contains("not authenticated")) {
            return buildResponse(HttpStatus.UNAUTHORIZED, message, "UNAUTHENTICATED");
        }

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, message, "INTERNAL_ERROR");
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message, String error) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", Instant.now().toString());
        response.put("status", status.value());
        response.put("error", error);
        response.put("message", message);
        return ResponseEntity.status(status).body(response);
    }
}
