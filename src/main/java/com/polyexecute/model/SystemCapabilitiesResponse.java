package com.polyexecute.model;

import java.util.Map;

public record SystemCapabilitiesResponse(
        String configuredMode,
        String activeSandboxStrategy,
        boolean dockerAvailable,
        int timeoutSeconds,
        int memoryLimitMb,
        double cpuLimit,
        Map<String, Boolean> languageAvailability
) {
}
