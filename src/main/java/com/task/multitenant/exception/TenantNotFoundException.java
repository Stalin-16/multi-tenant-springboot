package com.task.multitenant.exception;

public class TenantNotFoundException extends RuntimeException {
    public TenantNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
