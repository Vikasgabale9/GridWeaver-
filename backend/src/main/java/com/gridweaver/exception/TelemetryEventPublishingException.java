package com.gridweaver.exception;

public class TelemetryEventPublishingException extends RuntimeException {
    public TelemetryEventPublishingException(String message, Throwable cause) {
        super(message, cause);
    }
}
