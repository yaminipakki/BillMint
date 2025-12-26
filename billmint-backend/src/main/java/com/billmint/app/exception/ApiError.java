package com.billmint.app.exception;

import java.time.Instant;
import java.util.Map;

public class ApiError {
    private final String code;
    private final String message;
    private final Instant timestamp;
    private final Map<String, Object> details;

    public ApiError(String code, String message, Instant timestamp, Map<String, Object> details) {
        this.code = code;
        this.message = message;
        this.timestamp = timestamp;
        this.details = details;
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
    public Map<String, Object> getDetails() { return details; }
}
