package com.polyexecute.service;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ExecutionStatus;
import com.polyexecute.model.ProcessResult;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Module: Output Management
 * Formats, normalizes, and packages execution outputs into structured responses.
 */
@Service
public class OutputManagerService {

    public ExecutionResponse buildSuccessResponse(
            ProgrammingLanguage language,
            ProcessResult result,
            long compilationTimeMs,
            String sandboxMode) {

        ExecutionResponse response = createBaseResponse(
                language,
                ExecutionStatus.SUCCESS,
                true,
                "Program compiled and executed successfully.",
                result.durationMs(),
                compilationTimeMs,
                sandboxMode);

        String stdout = normalizeOutput(result.stdout());
        if (result.truncated()) {
            stdout += "\n[Output truncated to sandbox limit]";
        }
        response.setStdout(stdout);
        response.setStderr(normalizeOutput(result.stderr()));
        response.setOutputTruncated(result.truncated());
        return response;
    }

    public ExecutionResponse createBaseResponse(
            ProgrammingLanguage language,
            ExecutionStatus status,
            boolean success,
            String message,
            long executionTimeMs,
            long compilationTimeMs,
            String sandboxMode) {

        ExecutionResponse response = new ExecutionResponse();
        response.setLanguage(language.getId());
        response.setLanguageDisplayName(language.getDisplayName());
        response.setStatus(status);
        response.setSuccess(success);
        response.setMessage(message);
        response.setStdout("");
        response.setStderr("");
        response.setCompileError("");
        response.setRuntimeError("");
        response.setExecutionTimeMs(executionTimeMs);
        response.setCompilationTimeMs(compilationTimeMs);
        response.setSandboxMode(sandboxMode);
        response.setOutputTruncated(false);
        response.setExecutedAt(Instant.now());
        return response;
    }

    public String normalizeOutput(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return raw.replace("\r\n", "\n");
    }
}
