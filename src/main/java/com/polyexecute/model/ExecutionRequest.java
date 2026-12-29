package com.polyexecute.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ExecutionRequest {

    @NotBlank(message = "Programming language must be selected.")
    @Size(max = 32, message = "Language identifier is too long.")
    private String language;

    @NotBlank(message = "Source code cannot be empty.")
    @Size(max = 102400, message = "Source code exceeds maximum allowed size (100 KB).")
    private String sourceCode;

    @Size(max = 32768, message = "Standard input exceeds maximum allowed size (32 KB).")
    private String stdinInput = "";

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getStdinInput() {
        return stdinInput;
    }

    public void setStdinInput(String stdinInput) {
        this.stdinInput = stdinInput;
    }
}
