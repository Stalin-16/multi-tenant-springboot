package com.task.multitenant.exception;

public class TenantNotProvidedException extends RuntimeException {
    public TenantNotProvidedException(String message) {
        super(message);
    }
}
