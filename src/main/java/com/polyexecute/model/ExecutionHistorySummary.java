package com.polyexecute.model;

import java.time.Instant;

public record ExecutionHistorySummary(
        Long id,
        String language,
        String languageDisplayName,
        ExecutionStatus status,
        boolean success,
        long executionTimeMs,
        String sandboxMode,
        String summaryMessage,
        String codePreview,
        Instant executedAt
) {
}
