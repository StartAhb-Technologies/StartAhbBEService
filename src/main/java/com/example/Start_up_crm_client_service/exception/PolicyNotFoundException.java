package com.example.Start_up_crm_client_service.exception;

/**
 * Thrown when a requested policy document does not exist, or exists but is
 * not accessible to the requesting user (e.g. an employee requesting a
 * DRAFT/ARCHIVED document). Deliberately kept generic ("not found") so the
 * response never confirms/denies the existence of restricted documents.
 */
public class PolicyNotFoundException extends RuntimeException {
    public PolicyNotFoundException(String message) {
        super(message);
    }
}
