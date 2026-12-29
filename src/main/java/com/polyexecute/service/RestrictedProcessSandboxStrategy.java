package com.polyexecute.service;

import java.nio.file.Path;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.model.CompilationResult;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ProcessResult;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Restricted local sandbox strategy used when Docker is unavailable or disabled.
 * Enforces static security validation, clean minimal environment variables,
 * isolated per-job workspace, compilation/execution timeouts, and bounded output.
 */
@Component
public class RestrictedProcessSandboxStrategy implements SandboxStrategy {

    private final PolyExecuteProperties properties;
    private final SecurityValidator securityValidator;
    private final CompilationManagerService compilationManager;
    private final ProcessRunner processRunner;
    private final OutputManagerService outputManager;
    private final ErrorClassificationService errorClassifier;

    public RestrictedProcessSandboxStrategy(
            PolyExecuteProperties properties,
            SecurityValidator securityValidator,
            CompilationManagerService compilationManager,
            ProcessRunner processRunner,
            OutputManagerService outputManager,
            ErrorClassificationService errorClassifier) {
        this.properties = properties;
        this.securityValidator = securityValidator;
        this.compilationManager = compilationManager;
        this.processRunner = processRunner;
        this.outputManager = outputManager;
        this.errorClassifier = errorClassifier;
    }

    @Override
    public String getStrategyName() {
        return "SANDBOXED_LOCAL";
    }

    @Override
    public ExecutionResponse execute(
            Path workspace,
            ProgrammingLanguage language,
            String sourceCode,
            String stdinInput) throws Exception {

        securityValidator.validateForRestrictedLocalSandbox(language, sourceCode);

        Path sourceFile = compilationManager.writeSourceFile(workspace, language, sourceCode);
        CompilationResult compilation = compilationManager.compileForLocalSandbox(
                workspace, sourceFile, language, sourceCode);

        if (!compilation.success()) {
            return errorClassifier.buildCompilationErrorResponse(
                    language,
                    compilation.compilerOutput(),
                    compilation.compilationTimeMs(),
                    compilation.timedOut(),
                    getStrategyName());
        }

        Map<String, String> isolatedEnv = compilationManager.buildToolEnvironment(
                workspace, compilation.toolBinDir());

        ProcessResult runResult = processRunner.run(
                compilation.executionCommand(),
                workspace,
                isolatedEnv,
                stdinInput,
                properties.getExecution().getTimeoutSeconds(),
                properties.getExecution().getMaxOutputBytes());

        if (runResult.timedOut()) {
            return errorClassifier.buildTimeoutResponse(
                    language,
                    runResult.durationMs(),
                    compilation.compilationTimeMs(),
                    getStrategyName(),
                    runResult.stdout());
        }

        if (runResult.exitCode() != 0) {
            return errorClassifier.buildRuntimeErrorResponse(
                    language,
                    runResult,
                    compilation.compilationTimeMs(),
                    getStrategyName());
        }

        return outputManager.buildSuccessResponse(
                language,
                runResult,
                compilation.compilationTimeMs(),
                getStrategyName());
    }
}
