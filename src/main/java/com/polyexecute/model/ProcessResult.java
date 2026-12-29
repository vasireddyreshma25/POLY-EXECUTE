package com.polyexecute.model;

public record ProcessResult(
        int exitCode,
        String stdout,
        String stderr,
        long durationMs,
        boolean timedOut,
        boolean truncated
) {
}
