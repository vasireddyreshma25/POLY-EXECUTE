package com.polyexecute.exception;

import org.springframework.http.HttpStatus;

import com.polyexecute.model.ExecutionStatus;

public class SandboxUnavailableException extends PolyExecuteException {

    public SandboxUnavailableException(String message) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, ExecutionStatus.INTERNAL_ERROR);
    }
}
