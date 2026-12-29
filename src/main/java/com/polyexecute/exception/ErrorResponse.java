package com.polyexecute.exception;

import java.time.Instant;
import java.util.Map;

import com.polyexecute.model.ExecutionStatus;

public record ErrorResponse(
        ExecutionStatus status,
        boolean success,
        String message,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
}
