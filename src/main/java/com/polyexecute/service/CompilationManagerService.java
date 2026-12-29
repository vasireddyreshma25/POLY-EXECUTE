package com.polyexecute.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.configuration.SandboxConfig;
import com.polyexecute.exception.SandboxUnavailableException;
import com.polyexecute.model.CompilationResult;
import com.polyexecute.model.ProcessResult;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Module: Compilation Management
 * Manages isolated temporary workspaces, writes validated source files,
 * invokes language compilers (GCC, G++, Javac), and cleans up temp artifacts.
 */
@Service
public class CompilationManagerService {

    private static final Logger log = LoggerFactory.getLogger(CompilationManagerService.class);

    private final PolyExecuteProperties properties;
    private final SandboxConfig sandboxConfig;
    private final LanguageDetectionService languageDetectionService;
    private final ProcessRunner processRunner;

    public CompilationManagerService(
            PolyExecuteProperties properties,
            SandboxConfig sandboxConfig,
            LanguageDetectionService languageDetectionService,
            ProcessRunner processRunner) {
        this.properties = properties;
        this.sandboxConfig = sandboxConfig;
        this.languageDetectionService = languageDetectionService;
        this.processRunner = processRunner;
    }

    public Path createIsolatedWorkspace() throws IOException {
        Path root = Paths.get(properties.getExecution().getTempRoot());
        Files.createDirectories(root);
        Path jobDir = root.resolve("job-" + UUID.randomUUID());
        return Files.createDirectories(jobDir);
    }

    public Path writeSourceFile(Path workspace, ProgrammingLanguage language, String sourceCode) throws IOException {
        String fileName = resolveSourceFileName(language, sourceCode);
        Path sourcePath = workspace.resolve(fileName).normalize();
        if (!sourcePath.startsWith(workspace)) {
            throw new SecurityException("Resolved source file escaped isolated workspace.");
        }
        Files.writeString(sourcePath, sourceCode, StandardCharsets.UTF_8);
        return sourcePath;
    }

    public String resolveSourceFileName(ProgrammingLanguage language, String sourceCode) {
        return switch (language) {
            case C -> "main.c";
            case CPP -> "main.cpp";
            case JAVA -> languageDetectionService.resolveJavaMainClassName(sourceCode) + ".java";
            case PYTHON -> "main.py";
            case JAVASCRIPT -> "main.js";
        };
    }

    public CompilationResult compileForLocalSandbox(
            Path workspace,
            Path sourceFile,
            ProgrammingLanguage language,
            String sourceCode) throws IOException, InterruptedException {

        int compileTimeout = properties.getExecution().getCompileTimeoutSeconds();
        int maxOutputBytes = properties.getExecution().getMaxOutputBytes();
        int memoryLimitMb = Math.min(properties.getExecution().getMemoryLimitMb(), 256);

        return switch (language) {
            case C -> compileC(workspace, sourceFile, compileTimeout, maxOutputBytes);
            case CPP -> compileCpp(workspace, sourceFile, compileTimeout, maxOutputBytes);
            case JAVA -> compileJava(workspace, sourceFile, sourceCode, compileTimeout, maxOutputBytes, memoryLimitMb);
            case PYTHON -> preparePython(sourceFile);
            case JAVASCRIPT -> prepareJavaScript(sourceFile, memoryLimitMb);
        };
    }

    private CompilationResult compileC(Path workspace, Path sourceFile, int timeout, int maxBytes)
            throws IOException, InterruptedException {
        String gcc = sandboxConfig.getGccBinary()
                .orElseThrow(() -> new SandboxUnavailableException(
                        "C compiler (gcc) is not installed or configured on this server."));
        String exeName = sandboxConfig.isWindows() ? "program.exe" : "program";
        Path outputBinary = workspace.resolve(exeName);

        List<String> compileCmd = List.of(
                gcc,
                "-std=c11",
                "-O2",
                sourceFile.getFileName().toString(),
                "-o",
                exeName,
                "-lm"
        );

        ProcessResult result = processRunner.run(
                compileCmd,
                workspace,
                buildToolEnvironment(workspace, Path.of(gcc).getParent()),
                "",
                timeout,
                maxBytes);

        if (result.timedOut() || result.exitCode() != 0) {
            return new CompilationResult(false, workspace, sourceFile, List.of(), null,
                    combineCompileOutput(result), result.durationMs(), result.timedOut());
        }

        return new CompilationResult(true, workspace, sourceFile,
                List.of(outputBinary.toAbsolutePath().toString()), Path.of(gcc).getParent(),
                "", result.durationMs(), false);
    }

    private CompilationResult compileCpp(Path workspace, Path sourceFile, int timeout, int maxBytes)
            throws IOException, InterruptedException {
        String gpp = sandboxConfig.getGppBinary()
                .orElseThrow(() -> new SandboxUnavailableException(
                        "C++ compiler (g++) is not installed or configured on this server."));
        String exeName = sandboxConfig.isWindows() ? "program.exe" : "program";
        Path outputBinary = workspace.resolve(exeName);

        List<String> compileCmd = sandboxConfig.isWindows()
                ? List.of(gpp, "-std=c++17", "-O2", "-static",
                        sourceFile.getFileName().toString(), "-o", exeName)
                : List.of(gpp, "-std=c++17", "-O2",
                        sourceFile.getFileName().toString(), "-o", exeName);

        ProcessResult result = processRunner.run(
                compileCmd,
                workspace,
                buildToolEnvironment(workspace, Path.of(gpp).getParent()),
                "",
                timeout,
                maxBytes);

        if (result.timedOut() || result.exitCode() != 0) {
            return new CompilationResult(false, workspace, sourceFile, List.of(), null,
                    combineCompileOutput(result), result.durationMs(), result.timedOut());
        }

        return new CompilationResult(true, workspace, sourceFile,
                List.of(outputBinary.toAbsolutePath().toString()), Path.of(gpp).getParent(),
                "", result.durationMs(), false);
    }

    private CompilationResult compileJava(
            Path workspace,
            Path sourceFile,
            String sourceCode,
            int timeout,
            int maxBytes,
            int memoryLimitMb) throws IOException, InterruptedException {

        String javac = sandboxConfig.getJavacBinary()
                .orElseThrow(() -> new SandboxUnavailableException(
                        "Java compiler (javac) is not available on this server."));
        String java = sandboxConfig.getJavaBinary()
                .orElseThrow(() -> new SandboxUnavailableException(
                        "Java runtime (java) is not available on this server."));

        List<String> compileCmd = List.of(
                javac,
                "-encoding",
                "UTF-8",
                sourceFile.getFileName().toString()
        );

        ProcessResult result = processRunner.run(
                compileCmd,
                workspace,
                buildToolEnvironment(workspace, Path.of(javac).getParent()),
                "",
                timeout,
                maxBytes);

        if (result.timedOut() || result.exitCode() != 0) {
            return new CompilationResult(false, workspace, sourceFile, List.of(), null,
                    combineCompileOutput(result), result.durationMs(), result.timedOut());
        }

        String mainClass = languageDetectionService.resolveJavaMainClassName(sourceCode);
        List<String> execCmd = List.of(
                java,
                "-Xmx" + memoryLimitMb + "m",
                "-XX:+ExitOnOutOfMemoryError",
                "-Djava.io.tmpdir=" + workspace.toAbsolutePath(),
                "-cp",
                workspace.toAbsolutePath().toString(),
                mainClass
        );

        return new CompilationResult(true, workspace, sourceFile, execCmd,
                Path.of(java).getParent(), "", result.durationMs(), false);
    }

    private CompilationResult preparePython(Path sourceFile) {
        String python = sandboxConfig.getPythonBinary()
                .orElseThrow(() -> new SandboxUnavailableException(
                        "Python interpreter is not installed or configured on this server."));

        List<String> execCmd = List.of(
                python,
                "-I",
                "-u",
                sourceFile.getFileName().toString()
        );
        return new CompilationResult(true, sourceFile.getParent(), sourceFile, execCmd,
                Path.of(python).getParent(), "", 0L, false);
    }

    private CompilationResult prepareJavaScript(Path sourceFile, int memoryLimitMb) {
        String node = sandboxConfig.getNodeBinary()
                .orElseThrow(() -> new SandboxUnavailableException(
                        "Node.js runtime is not installed or configured on this server."));

        List<String> execCmd = List.of(
                node,
                "--max-old-space-size=" + memoryLimitMb,
                sourceFile.getFileName().toString()
        );
        return new CompilationResult(true, sourceFile.getParent(), sourceFile, execCmd,
                Path.of(node).getParent(), "", 0L, false);
    }

    public Map<String, String> buildToolEnvironment(Path workspace, Path toolBinDir) {
        Map<String, String> env = new HashMap<>();
        String tempDir = workspace.toAbsolutePath().toString();
        env.put("TEMP", tempDir);
        env.put("TMP", tempDir);

        if (sandboxConfig.isWindows()) {
            String systemRoot = System.getenv("SystemRoot");
            if (systemRoot == null || systemRoot.isBlank()) {
                systemRoot = "C:\\WINDOWS";
            }
            env.put("SystemRoot", systemRoot);
            env.put("WINDIR", systemRoot);
            StringBuilder pathBuilder = new StringBuilder();
            if (toolBinDir != null) {
                pathBuilder.append(toolBinDir.toAbsolutePath()).append(";");
            }
            pathBuilder.append(systemRoot).append("\\System32");
            env.put("PATH", pathBuilder.toString());
        } else {
            String path = toolBinDir != null
                    ? toolBinDir.toAbsolutePath() + ":/usr/bin:/bin"
                    : "/usr/local/bin:/usr/bin:/bin";
            env.put("PATH", path);
        }
        return env;
    }

    private String combineCompileOutput(ProcessResult result) {
        String stderr = result.stderr() == null ? "" : result.stderr().trim();
        String stdout = result.stdout() == null ? "" : result.stdout().trim();
        if (!stderr.isEmpty() && !stdout.isEmpty()) {
            return stderr + "\n" + stdout;
        }
        return !stderr.isEmpty() ? stderr : stdout;
    }

    public void cleanupWorkspace(Path workspace) {
        if (workspace == null || !Files.exists(workspace)) {
            return;
        }
        try (var paths = Files.walk(workspace)) {
            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            log.debug("Failed to delete temp file {}: {}", path, ex.getMessage());
                        }
                    });
        } catch (IOException ex) {
            log.warn("Failed to walk temp workspace {} for cleanup: {}", workspace, ex.getMessage());
        }
    }
}
