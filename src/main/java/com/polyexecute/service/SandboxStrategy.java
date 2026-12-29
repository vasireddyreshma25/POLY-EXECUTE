package com.polyexecute.service;

import java.nio.file.Path;

import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ProgrammingLanguage;

public interface SandboxStrategy {

    String getStrategyName();

    ExecutionResponse execute(
            Path workspace,
            ProgrammingLanguage language,
            String sourceCode,
            String stdinInput) throws Exception;
}
