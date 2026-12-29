package com.polyexecute.exception;

import org.springframework.http.HttpStatus;

import com.polyexecute.model.ExecutionStatus;

public class SandboxSecurityException extends PolyExecuteException {

    public SandboxSecurityException(String message) {
        super(message, HttpStatus.FORBIDDEN, ExecutionStatus.SECURITY_VIOLATION);
    }
}
