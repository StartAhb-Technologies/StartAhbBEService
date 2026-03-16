package com.startahb.crm.tracking.exception;

import com.startahb.crm.tracking.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class StartAhbAttendanceExceptionHandler {

    @ExceptionHandler(AttendanceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleAttendanceNotFound(
            AttendanceNotFoundException ex) {

        return ResponseEntity
                .status(ex.getStatus())
                .body(ApiResponse.failure(
                        ex.getMessage(),
                        ex.getStatus().value()
                ));
    }
}
