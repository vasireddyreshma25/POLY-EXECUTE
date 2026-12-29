package com.polyexecute.service;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ProcessResult;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Executes untrusted code inside an ephemeral, network-isolated Docker container
 * with strict CPU, memory, PID, and read-only root filesystem limits.
 */
@Component
public class DockerSandboxStrategy implements SandboxStrategy {

    private final PolyExecuteProperties properties;
    private final CompilationManagerService compilationManager;
    private final LanguageDetectionService languageDetectionService;
    private final ProcessRunner processRunner;
    private final OutputManagerService outputManager;
    private final ErrorClassificationService errorClassifier;

    public DockerSandboxStrategy(
            PolyExecuteProperties properties,
            CompilationManagerService compilationManager,
            LanguageDetectionService languageDetectionService,
            ProcessRunner processRunner,
            OutputManagerService outputManager,
            ErrorClassificationService errorClassifier) {
        this.properties = properties;
        this.compilationManager = compilationManager;
        this.languageDetectionService = languageDetectionService;
        this.processRunner = processRunner;
        this.outputManager = outputManager;
        this.errorClassifier = errorClassifier;
    }

    @Override
    public String getStrategyName() {
        return "DOCKER_CONTAINER";
    }

    @Override
    public ExecutionResponse execute(
            Path workspace,
            ProgrammingLanguage language,
            String sourceCode,
            String stdinInput) throws Exception {

        Path sourceFile = compilationManager.writeSourceFile(workspace, language, sourceCode);
        String containerName = "polyexec-" + UUID.randomUUID().toString().substring(0, 12);
        String image = resolveImage(language);
        String innerScript = buildInnerContainerCommand(language, sourceFile.getFileName().toString(), sourceCode);

        int timeout = properties.getExecution().getTimeoutSeconds()
                + (language.isCompiled() ? properties.getExecution().getCompileTimeoutSeconds() : 0);

        List<String> dockerCmd = List.of(
                "docker", "run",
                "--rm",
                "-i",
                "--name", containerName,
                "--network=none",
                "--memory=" + properties.getExecution().getMemoryLimitMb() + "m",
                "--memory-swap=" + properties.getExecution().getMemoryLimitMb() + "m",
                "--cpus=" + properties.getExecution().getCpuLimit(),
                "--pids-limit=" + properties.getExecution().getPidsLimit(),
                "--read-only",
                "--tmpfs", "/tmp:rw,noexec,nosuid,size=64m",
                "--cap-drop=ALL",
                "--security-opt=no-new-privileges:true",
                "-v", workspace.toAbsolutePath() + ":/workspace:rw",
                "-w", "/workspace",
                image,
                "sh", "-c", innerScript
        );

        try {
            ProcessResult result = processRunner.run(
                    dockerCmd,
                    workspace,
                    null,
                    stdinInput,
                    timeout,
                    properties.getExecution().getMaxOutputBytes());

            if (result.timedOut()) {
                forceRemoveContainer(containerName);
                return errorClassifier.buildTimeoutResponse(
                        language, result.durationMs(), 0L, getStrategyName(), result.stdout());
            }

            if (result.exitCode() == 101) {
                return errorClassifier.buildCompilationErrorResponse(
                        language, result.stderr().isBlank() ? result.stdout() : result.stderr(),
                        result.durationMs(), false, getStrategyName());
            }

            if (result.exitCode() != 0) {
                return errorClassifier.buildRuntimeErrorResponse(
                        language, result, 0L, getStrategyName());
            }

            return outputManager.buildSuccessResponse(language, result, 0L, getStrategyName());
        } finally {
            forceRemoveContainer(containerName);
        }
    }

    private String resolveImage(ProgrammingLanguage language) {
        PolyExecuteProperties.Docker docker = properties.getDocker();
        return switch (language) {
            case C -> docker.getcImage();
            case CPP -> docker.getCppImage();
            case JAVA -> docker.getJavaImage();
            case PYTHON -> docker.getPythonImage();
            case JAVASCRIPT -> docker.getJavascriptImage();
        };
    }

    private String buildInnerContainerCommand(ProgrammingLanguage language, String fileName, String sourceCode) {
        return switch (language) {
            case C -> "gcc -std=c11 -O2 " + fileName + " -o /tmp/app -lm || exit 101; exec /tmp/app";
            case CPP -> "g++ -std=c++17 -O2 " + fileName + " -o /tmp/app || exit 101; exec /tmp/app";
            case JAVA -> {
                String mainClass = languageDetectionService.resolveJavaMainClassName(sourceCode);
                int memMb = Math.min(properties.getExecution().getMemoryLimitMb(), 256);
                yield "javac -encoding UTF-8 -d /tmp " + fileName
                        + " || exit 101; exec java -Xmx" + memMb + "m -cp /tmp " + mainClass;
            }
            case PYTHON -> "exec python3 -I -u " + fileName;
            case JAVASCRIPT -> {
                int memMb = Math.min(properties.getExecution().getMemoryLimitMb(), 256);
                yield "exec node --max-old-space-size=" + memMb + " " + fileName;
            }
        };
    }

    private void forceRemoveContainer(String containerName) {
        try {
            Process proc = new ProcessBuilder("docker", "rm", "-f", containerName)
                    .redirectErrorStream(true)
                    .start();
            proc.waitFor(3, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
    }
}
