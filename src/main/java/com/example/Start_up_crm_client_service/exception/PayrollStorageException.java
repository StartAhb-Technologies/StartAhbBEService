package com.example.Start_up_crm_client_service.exception;

public class PayrollStorageException extends  RuntimeException
{
    public PayrollStorageException(String message)
    {
        super(message);
    }
    public PayrollStorageException(String message, Throwable cause)
    {
        super(message, cause);
    }

}
