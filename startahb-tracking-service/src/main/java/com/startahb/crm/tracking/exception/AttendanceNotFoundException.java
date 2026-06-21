package com.startahb.crm.tracking.exception;

import org.springframework.http.HttpStatus;

public class AttendanceNotFoundException extends RuntimeException {

    private final HttpStatus status;

    public AttendanceNotFoundException(String message) {
        super(message);
        this.status = HttpStatus.NOT_FOUND;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
