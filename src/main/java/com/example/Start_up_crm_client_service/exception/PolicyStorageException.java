package com.example.Start_up_crm_client_service.exception;

/**
 * Thrown when reading/writing/deleting a policy document file on disk fails,
 * or when an uploaded file fails validation (empty file, disallowed type,
 * oversized file, etc).
 */
public class PolicyStorageException extends RuntimeException {
    public PolicyStorageException(String message) {
        super(message);
    }

    public PolicyStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
