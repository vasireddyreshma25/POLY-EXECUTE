package com.polyexecute.service;

import org.springframework.stereotype.Service;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ExecutionStatus;
import com.polyexecute.model.ProcessResult;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Module: Error Handling
 * Classifies compilation failures, runtime errors, and execution timeouts
 * into structured diagnostic messages.
 */
@Service
public class ErrorClassificationService {

    private final PolyExecuteProperties properties;
    private final OutputManagerService outputManager;

    public ErrorClassificationService(PolyExecuteProperties properties, OutputManagerService outputManager) {
        this.properties = properties;
        this.outputManager = outputManager;
    }

    public ExecutionResponse buildCompilationErrorResponse(
            ProgrammingLanguage language,
            String rawCompilerOutput,
            long compilationTimeMs,
            boolean timedOut,
            String sandboxMode) {

        String message = timedOut
                ? "Compilation timed out after " + properties.getExecution().getCompileTimeoutSeconds() + "s."
                : "Compilation failed. Fix the compiler errors and try again.";

        ExecutionResponse response = outputManager.createBaseResponse(
                language,
                ExecutionStatus.COMPILATION_ERROR,
                false,
                message,
                0L,
                compilationTimeMs,
                sandboxMode);

        String normalized = outputManager.normalizeOutput(rawCompilerOutput);
        if (normalized.isBlank() && timedOut) {
            normalized = "Compiler process exceeded the time limit and was terminated.";
        }
        response.setCompileError(normalized);
        response.setStderr(normalized);
        return response;
    }

    public ExecutionResponse buildRuntimeErrorResponse(
            ProgrammingLanguage language,
            ProcessResult result,
            long compilationTimeMs,
            String sandboxMode) {

        String message = "Program exited with non-zero status code " + result.exitCode() + ".";
        ExecutionResponse response = outputManager.createBaseResponse(
                language,
                ExecutionStatus.RUNTIME_ERROR,
                false,
                message,
                result.durationMs(),
                compilationTimeMs,
                sandboxMode);

        String stderr = outputManager.normalizeOutput(result.stderr());
        if (stderr.isBlank()) {
            stderr = "Process terminated abnormally with exit code " + result.exitCode() + ".";
        }
        response.setStdout(outputManager.normalizeOutput(result.stdout()));
        response.setStderr(stderr);
        response.setRuntimeError(stderr);
        response.setOutputTruncated(result.truncated());
        return response;
    }

    public ExecutionResponse buildTimeoutResponse(
            ProgrammingLanguage language,
            long executionTimeMs,
            long compilationTimeMs,
            String sandboxMode,
            String partialStdout) {

        int limit = properties.getExecution().getTimeoutSeconds();
        String message = "Execution timed out after " + limit + " seconds (infinite loop or heavy computation).";
        ExecutionResponse response = outputManager.createBaseResponse(
                language,
                ExecutionStatus.TIMEOUT,
                false,
                message,
                executionTimeMs,
                compilationTimeMs,
                sandboxMode);

        response.setStdout(outputManager.normalizeOutput(partialStdout));
        response.setRuntimeError(message);
        response.setStderr(message);
        return response;
    }
}
