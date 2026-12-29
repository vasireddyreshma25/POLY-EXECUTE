package com.polyexecute.exception;

import org.springframework.http.HttpStatus;

import com.polyexecute.model.ExecutionStatus;

public class HistoryNotFoundException extends PolyExecuteException {

    public HistoryNotFoundException(Long id) {
        super("Execution history entry not found for id: " + id,
                HttpStatus.NOT_FOUND,
                ExecutionStatus.VALIDATION_ERROR);
    }
}
