package com.polyexecute.model;

public enum ExecutionStatus {
    SUCCESS("Execution Successful"),
    COMPILATION_ERROR("Compilation Failed"),
    RUNTIME_ERROR("Runtime Error"),
    TIMEOUT("Execution Timed Out"),
    SECURITY_VIOLATION("Security Policy Violation"),
    VALIDATION_ERROR("Invalid Input"),
    INTERNAL_ERROR("Internal Execution Error");

    private final String defaultMessage;

    ExecutionStatus(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
