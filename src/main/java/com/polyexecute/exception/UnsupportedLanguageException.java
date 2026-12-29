package com.polyexecute.exception;

import org.springframework.http.HttpStatus;

import com.polyexecute.model.ExecutionStatus;

public class UnsupportedLanguageException extends PolyExecuteException {

    public UnsupportedLanguageException(String language) {
        super("Unsupported programming language: '" + language
                + "'. Supported languages: C, C++, Java, Python, JavaScript.",
                HttpStatus.BAD_REQUEST,
                ExecutionStatus.VALIDATION_ERROR);
    }
}
