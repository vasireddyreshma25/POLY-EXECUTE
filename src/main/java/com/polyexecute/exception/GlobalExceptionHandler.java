package com.polyexecute.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.polyexecute.model.ExecutionStatus;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(PolyExecuteException.class)
    public ResponseEntity<ErrorResponse> handlePolyExecuteException(PolyExecuteException ex) {
        ErrorResponse body = new ErrorResponse(
                ex.getExecutionStatus(),
                false,
                ex.getMessage(),
                Map.of(),
                Instant.now());
        return ResponseEntity.status(ex.getHttpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        String firstMessage = fieldErrors.values().stream()
                .findFirst()
                .orElse("Request validation failed.");
        ErrorResponse body = new ErrorResponse(
                ExecutionStatus.VALIDATION_ERROR,
                false,
                firstMessage,
                fieldErrors,
                Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableJson(HttpMessageNotReadableException ex) {
        ErrorResponse body = new ErrorResponse(
                ExecutionStatus.VALIDATION_ERROR,
                false,
                "Malformed JSON request payload.",
                Map.of(),
                Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoResourceFoundException ex) {
        ErrorResponse body = new ErrorResponse(
                ExecutionStatus.VALIDATION_ERROR,
                false,
                "Requested resource was not found.",
                Map.of(),
                Instant.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unhandled exception in Poly Execute", ex);
        ErrorResponse body = new ErrorResponse(
                ExecutionStatus.INTERNAL_ERROR,
                false,
                "Unexpected server error occurred while processing the request.",
                Map.of(),
                Instant.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
