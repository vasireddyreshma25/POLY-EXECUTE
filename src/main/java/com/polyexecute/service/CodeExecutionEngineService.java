package com.polyexecute.service;

import java.nio.file.Path;

import org.springframework.stereotype.Service;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.configuration.SandboxConfig;
import com.polyexecute.exception.PolyExecuteException;
import com.polyexecute.exception.SandboxUnavailableException;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ExecutionStatus;
import com.polyexecute.model.ProgrammingLanguage;
import com.polyexecute.model.SandboxMode;

/**
 * Module: Code Execution Engine
 * Selects the appropriate sandbox strategy (Docker vs Restricted Local Process),
 * creates an isolated temporary workspace, runs execution, and guarantees cleanup.
 */
@Service
public class CodeExecutionEngineService {

    private final PolyExecuteProperties properties;
    private final SandboxConfig sandboxConfig;
    private final CompilationManagerService compilationManager;
    private final DockerSandboxStrategy dockerSandboxStrategy;
    private final RestrictedProcessSandboxStrategy restrictedProcessSandboxStrategy;

    public CodeExecutionEngineService(
            PolyExecuteProperties properties,
            SandboxConfig sandboxConfig,
            CompilationManagerService compilationManager,
            DockerSandboxStrategy dockerSandboxStrategy,
            RestrictedProcessSandboxStrategy restrictedProcessSandboxStrategy) {
        this.properties = properties;
        this.sandboxConfig = sandboxConfig;
        this.compilationManager = compilationManager;
        this.dockerSandboxStrategy = dockerSandboxStrategy;
        this.restrictedProcessSandboxStrategy = restrictedProcessSandboxStrategy;
    }

    public SandboxStrategy selectSandboxStrategy() {
        SandboxMode mode = properties.getExecution().getMode();
        return switch (mode) {
            case DOCKER -> {
                if (!sandboxConfig.isDockerAvailable()) {
                    throw new SandboxUnavailableException(
                            "Docker execution mode is required, but the Docker daemon is not running.");
                }
                yield dockerSandboxStrategy;
            }
            case SANDBOXED_LOCAL -> restrictedProcessSandboxStrategy;
            case AUTO -> sandboxConfig.isDockerAvailable()
                    ? dockerSandboxStrategy
                    : restrictedProcessSandboxStrategy;
        };
    }

    public ExecutionResponse execute(
            ProgrammingLanguage language,
            String sourceCode,
            String stdinInput) {

        SandboxStrategy strategy = selectSandboxStrategy();
        Path workspace = null;
        try {
            workspace = compilationManager.createIsolatedWorkspace();
            return strategy.execute(workspace, language, sourceCode, stdinInput);
        } catch (PolyExecuteException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new PolyExecuteException(
                    "Code execution failed: " + ex.getMessage(),
                    ex,
                    org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                    ExecutionStatus.INTERNAL_ERROR);
        } finally {
            compilationManager.cleanupWorkspace(workspace);
        }
    }
}
