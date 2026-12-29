package com.polyexecute.exception;

import org.springframework.http.HttpStatus;

import com.polyexecute.model.ExecutionStatus;

public class ValidationException extends PolyExecuteException {

    public ValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST, ExecutionStatus.VALIDATION_ERROR);
    }
}
