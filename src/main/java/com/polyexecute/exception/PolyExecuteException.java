package com.polyexecute.exception;

import org.springframework.http.HttpStatus;

import com.polyexecute.model.ExecutionStatus;

public class PolyExecuteException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final ExecutionStatus executionStatus;

    public PolyExecuteException(String message, HttpStatus httpStatus, ExecutionStatus executionStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.executionStatus = executionStatus;
    }

    public PolyExecuteException(String message, Throwable cause, HttpStatus httpStatus, ExecutionStatus executionStatus) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.executionStatus = executionStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public ExecutionStatus getExecutionStatus() {
        return executionStatus;
    }
}
