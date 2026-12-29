package com.polyexecute.model;

import java.nio.file.Path;
import java.util.List;

public record CompilationResult(
        boolean success,
        Path workingDirectory,
        Path sourceFile,
        List<String> executionCommand,
        Path toolBinDir,
        String compilerOutput,
        long compilationTimeMs,
        boolean timedOut
) {
}
