package com.task.multitenant.exception;

public class ResourceLimitExceededException extends BusinessException {
    public ResourceLimitExceededException(String message) {
        super(message);
    }
    
    public ResourceLimitExceededException(String resourceType, int limit) {
        super(String.format("%s limit exceeded (max %d)", resourceType, limit));
    }
}
