package com.polyexecute.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.exception.SandboxSecurityException;
import com.polyexecute.exception.ValidationException;
import com.polyexecute.model.ExecutionRequest;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Validates incoming payloads and screens untrusted code before execution.
 */
@Service
public class SecurityValidator {

    private static final List<Pattern> JAVA_DANGEROUS_PATTERNS = List.of(
            Pattern.compile("\\bRuntime\\s*\\.\\s*getRuntime\\s*\\("),
            Pattern.compile("\\bProcessBuilder\\b"),
            Pattern.compile("\\bSystem\\s*\\.\\s*(getenv|getProperties|setProperty|load|loadLibrary)\\b"),
            Pattern.compile("\\bjava\\.nio\\.file\\.(Files|Paths|FileSystems)\\b"),
            Pattern.compile("\\bjava\\.io\\.(File|FileWriter|FileOutputStream|RandomAccessFile)\\b"),
            Pattern.compile("\\bjava\\.net\\.(Socket|ServerSocket|URL|HttpURLConnection)\\b")
    );

    private static final List<Pattern> PYTHON_DANGEROUS_PATTERNS = List.of(
            Pattern.compile("\\b(os|subprocess|pty|ctypes|socket|shutil|pathlib)\\b"),
            Pattern.compile("\\b__import__\\s*\\("),
            Pattern.compile("\\bexec\\s*\\(")
    );

    private static final List<Pattern> JS_DANGEROUS_PATTERNS = List.of(
            Pattern.compile("\\bchild_process\\b"),
            Pattern.compile("\\bprocess\\s*\\.\\s*(env|exit|kill|binding)\\b"),
            Pattern.compile("\\brequire\\s*\\(\\s*['\"](net|http|https|dgram|cluster|worker_threads)['\"]\\s*\\)")
    );

    private static final List<Pattern> C_CPP_DANGEROUS_PATTERNS = List.of(
            Pattern.compile("\\bsystem\\s*\\("),
            Pattern.compile("\\bpopen\\s*\\("),
            Pattern.compile("\\b(execv|execl|execve|execlp|execvp|fork)\\s*\\("),
            Pattern.compile("#\\s*include\\s*[<\"].*\\.\\.")
    );

    private final PolyExecuteProperties properties;

    public SecurityValidator(PolyExecuteProperties properties) {
        this.properties = properties;
    }

    public void validateRequest(ExecutionRequest request) {
        if (request == null) {
            throw new ValidationException("Execution request cannot be null.");
        }
        String code = request.getSourceCode();
        if (code == null || code.isBlank()) {
            throw new ValidationException("Source code cannot be empty.");
        }
        if (code.indexOf('\0') >= 0) {
            throw new SandboxSecurityException("Source code contains illegal null bytes.");
        }
        int codeBytes = code.getBytes(StandardCharsets.UTF_8).length;
        if (codeBytes > properties.getExecution().getMaxCodeBytes()) {
            throw new ValidationException("Source code size (" + codeBytes
                    + " bytes) exceeds maximum limit of "
                    + properties.getExecution().getMaxCodeBytes() + " bytes.");
        }

        String stdin = request.getStdinInput();
        if (stdin != null) {
            if (stdin.indexOf('\0') >= 0) {
                throw new SandboxSecurityException("Standard input contains illegal null bytes.");
            }
            int stdinBytes = stdin.getBytes(StandardCharsets.UTF_8).length;
            if (stdinBytes > properties.getExecution().getMaxStdinBytes()) {
                throw new ValidationException("Standard input exceeds maximum limit of "
                        + properties.getExecution().getMaxStdinBytes() + " bytes.");
            }
        }
    }

    /**
     * Applies static security policy checks when executing in restricted local mode
     * (without container OS isolation).
     */
    public void validateForRestrictedLocalSandbox(ProgrammingLanguage language, String sourceCode) {
        List<Pattern> patterns = switch (language) {
            case JAVA -> JAVA_DANGEROUS_PATTERNS;
            case PYTHON -> PYTHON_DANGEROUS_PATTERNS;
            case JAVASCRIPT -> JS_DANGEROUS_PATTERNS;
            case C, CPP -> C_CPP_DANGEROUS_PATTERNS;
        };

        for (Pattern pattern : patterns) {
            if (pattern.matcher(sourceCode).find()) {
                throw new SandboxSecurityException(
                        "Restricted sandbox blocked potentially unsafe host/system API usage matching policy rule: "
                                + pattern.pattern()
                                + ". Enable Docker mode for full container-isolated execution.");
            }
        }

        if (language == ProgrammingLanguage.JAVA
                && Pattern.compile("^\\s*package\\s+", Pattern.MULTILINE).matcher(sourceCode).find()) {
            throw new ValidationException("Java package declarations are not supported. Use the default package.");
        }
    }
}
