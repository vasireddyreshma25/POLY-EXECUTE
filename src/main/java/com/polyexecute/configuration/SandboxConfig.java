package com.polyexecute.configuration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.polyexecute.model.ProgrammingLanguage;

import jakarta.annotation.PostConstruct;

/**
 * Resolves compiler/interpreter binaries and checks whether Docker daemon
 * is accessible on the host machine.
 */
@Component
public class SandboxConfig {

    private static final Logger log = LoggerFactory.getLogger(SandboxConfig.class);

    private final PolyExecuteProperties properties;
    private final boolean windows = System.getProperty("os.name", "")
            .toLowerCase(Locale.ROOT).contains("win");

    private String gccBinary;
    private String gppBinary;
    private String javacBinary;
    private String javaBinary;
    private String pythonBinary;
    private String nodeBinary;
    private boolean dockerAvailable;

    public SandboxConfig(PolyExecuteProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void initialize() {
        ensureTempRoot();

        PolyExecuteProperties.Tools tools = properties.getTools();
        this.gccBinary = resolveExecutable(tools.getGccPath(), windows ? "gcc.exe" : "gcc",
                List.of(
                        "C:\\Program Files\\CodeBlocks\\MinGW\\bin\\gcc.exe",
                        "C:\\mingw64\\bin\\gcc.exe",
                        "C:\\msys64\\ucrt64\\bin\\gcc.exe",
                        "C:\\msys64\\mingw64\\bin\\gcc.exe"
                ));
        this.gppBinary = resolveExecutable(tools.getGppPath(), windows ? "g++.exe" : "g++",
                List.of(
                        "C:\\Program Files\\CodeBlocks\\MinGW\\bin\\g++.exe",
                        "C:\\mingw64\\bin\\g++.exe",
                        "C:\\msys64\\ucrt64\\bin\\g++.exe",
                        "C:\\msys64\\mingw64\\bin\\g++.exe"
                ));

        String currentJavaHomeBin = Path.of(System.getProperty("java.home"), "bin",
                windows ? "java.exe" : "java").toString();
        String currentJavacHomeBin = Path.of(System.getProperty("java.home"), "bin",
                windows ? "javac.exe" : "javac").toString();

        this.javaBinary = resolveExecutable(tools.getJavaPath(), windows ? "java.exe" : "java",
                List.of(currentJavaHomeBin));
        this.javacBinary = resolveExecutable(tools.getJavacPath(), windows ? "javac.exe" : "javac",
                List.of(currentJavacHomeBin));

        this.pythonBinary = resolvePythonExecutable(tools.getPythonPath());
        this.nodeBinary = resolveExecutable(tools.getNodePath(), windows ? "node.exe" : "node",
                List.of("C:\\Program Files\\nodejs\\node.exe"));

        this.dockerAvailable = checkDockerDaemon();

        log.info("Poly Execute Sandbox initialized -> mode={}, dockerAvailable={}, gcc={}, g++={}, javac={}, python={}, node={}",
                properties.getExecution().getMode(), dockerAvailable,
                gccBinary, gppBinary, javacBinary, pythonBinary, nodeBinary);
    }

    private void ensureTempRoot() {
        try {
            Path root = Paths.get(properties.getExecution().getTempRoot());
            Files.createDirectories(root);
        } catch (Exception ex) {
            log.warn("Could not pre-create temp root directory: {}", ex.getMessage());
        }
    }

    private String resolvePythonExecutable(String configured) {
        List<String> candidates = new ArrayList<>();
        if (configured != null && !configured.isBlank()) {
            candidates.add(configured.trim());
        }
        if (windows) {
            String localPrograms = System.getenv("LOCALAPPDATA");
            if (localPrograms != null) {
                Path pyDir = Paths.get(localPrograms, "Programs", "Python");
                if (Files.isDirectory(pyDir)) {
                    try (var stream = Files.list(pyDir)) {
                        stream.filter(Files::isDirectory)
                                .map(dir -> dir.resolve("python.exe").toString())
                                .forEach(candidates::add);
                    } catch (Exception ignored) {
                    }
                }
            }
            candidates.addAll(findInPath("python.exe"));
            candidates.addAll(findInPath("python3.exe"));
            candidates.add("python");
        } else {
            candidates.addAll(findInPath("python3"));
            candidates.addAll(findInPath("python"));
            candidates.add("python3");
            candidates.add("python");
        }

        for (String candidate : candidates) {
            if (isRunnableBinary(candidate, "--version")) {
                return candidate;
            }
        }
        return null;
    }

    private String resolveExecutable(String configured, String binaryName, List<String> fallbacks) {
        List<String> candidates = new ArrayList<>();
        if (configured != null && !configured.isBlank()) {
            candidates.add(configured.trim());
        }
        candidates.addAll(findInPath(binaryName));
        candidates.addAll(fallbacks);

        for (String candidate : candidates) {
            if (candidate != null && Files.isRegularFile(Paths.get(candidate))) {
                return candidate;
            }
        }
        return null;
    }

    private List<String> findInPath(String binaryName) {
        List<String> matches = new ArrayList<>();
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null || pathEnv.isBlank()) {
            return matches;
        }
        for (String dir : pathEnv.split(File.pathSeparator)) {
            if (dir.isBlank()) {
                continue;
            }
            Path candidate = Paths.get(dir.trim(), binaryName);
            if (Files.exists(candidate, LinkOption.NOFOLLOW_LINKS)
                    && !Files.isDirectory(candidate, LinkOption.NOFOLLOW_LINKS)) {
                matches.add(candidate.toString());
            }
        }
        return matches;
    }

    private boolean isRunnableBinary(String binaryPath, String arg) {
        if (binaryPath == null || binaryPath.isBlank()) {
            return false;
        }
        try {
            Process process = new ProcessBuilder(binaryPath, arg)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(3, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean checkDockerDaemon() {
        try {
            Process process = new ProcessBuilder("docker", "info")
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(3, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean isLanguageLocallyAvailable(ProgrammingLanguage language) {
        return switch (language) {
            case C -> gccBinary != null;
            case CPP -> gppBinary != null;
            case JAVA -> javacBinary != null && javaBinary != null;
            case PYTHON -> pythonBinary != null;
            case JAVASCRIPT -> nodeBinary != null;
        };
    }

    public Optional<String> getGccBinary() {
        return Optional.ofNullable(gccBinary);
    }

    public Optional<String> getGppBinary() {
        return Optional.ofNullable(gppBinary);
    }

    public Optional<String> getJavacBinary() {
        return Optional.ofNullable(javacBinary);
    }

    public Optional<String> getJavaBinary() {
        return Optional.ofNullable(javaBinary);
    }

    public Optional<String> getPythonBinary() {
        return Optional.ofNullable(pythonBinary);
    }

    public Optional<String> getNodeBinary() {
        return Optional.ofNullable(nodeBinary);
    }

    public boolean isDockerAvailable() {
        return dockerAvailable;
    }

    public boolean isWindows() {
        return windows;
    }
}
