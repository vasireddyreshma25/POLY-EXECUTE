package com.polyexecute.service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.configuration.SandboxConfig;
import com.polyexecute.model.ExecutionHistory;
import com.polyexecute.model.ExecutionRequest;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ProgrammingLanguage;
import com.polyexecute.model.SystemCapabilitiesResponse;

/**
 * Module: Code Submission
 * Coordinates input validation, language resolution, sandboxed execution,
 * and persistence to execution history.
 */
@Service
public class CodeSubmissionService {

    private final SecurityValidator securityValidator;
    private final LanguageDetectionService languageDetectionService;
    private final CodeExecutionEngineService executionEngine;
    private final ExecutionHistoryService historyService;
    private final PolyExecuteProperties properties;
    private final SandboxConfig sandboxConfig;

    public CodeSubmissionService(
            SecurityValidator securityValidator,
            LanguageDetectionService languageDetectionService,
            CodeExecutionEngineService executionEngine,
            ExecutionHistoryService historyService,
            PolyExecuteProperties properties,
            SandboxConfig sandboxConfig) {
        this.securityValidator = securityValidator;
        this.languageDetectionService = languageDetectionService;
        this.executionEngine = executionEngine;
        this.historyService = historyService;
        this.properties = properties;
        this.sandboxConfig = sandboxConfig;
    }

    public ExecutionResponse submitAndExecute(ExecutionRequest request) {
        securityValidator.validateRequest(request);
        ProgrammingLanguage language = languageDetectionService.detectLanguage(request.getLanguage());

        ExecutionResponse response = executionEngine.execute(
                language,
                request.getSourceCode(),
                request.getStdinInput());

        ExecutionHistory saved = historyService.recordExecution(language, request, response);
        response.setExecutionId(saved.getId());
        return response;
    }

    public SystemCapabilitiesResponse getSystemCapabilities() {
        Map<String, Boolean> availability = new LinkedHashMap<>();
        boolean docker = sandboxConfig.isDockerAvailable();
        for (ProgrammingLanguage lang : ProgrammingLanguage.values()) {
            availability.put(lang.getId(), docker || sandboxConfig.isLanguageLocallyAvailable(lang));
        }

        String activeStrategy = "UNAVAILABLE";
        try {
            activeStrategy = executionEngine.selectSandboxStrategy().getStrategyName();
        } catch (Exception ignored) {
        }

        return new SystemCapabilitiesResponse(
                properties.getExecution().getMode().name(),
                activeStrategy,
                docker,
                properties.getExecution().getTimeoutSeconds(),
                properties.getExecution().getMemoryLimitMb(),
                properties.getExecution().getCpuLimit(),
                availability);
    }
}
