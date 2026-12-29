package com.polyexecute;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.exception.SandboxSecurityException;
import com.polyexecute.exception.ValidationException;
import com.polyexecute.model.ExecutionRequest;
import com.polyexecute.model.ProgrammingLanguage;
import com.polyexecute.service.SecurityValidator;

class SecurityValidatorTest {

    private final SecurityValidator validator = new SecurityValidator(new PolyExecuteProperties());

    @Test
    void acceptsValidRequest() {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("python");
        req.setSourceCode("print('hello')");
        req.setStdinInput("world");
        assertDoesNotThrow(() -> validator.validateRequest(req));
    }

    @Test
    void rejectsEmptyOrNullByteCode() {
        ExecutionRequest empty = new ExecutionRequest();
        empty.setLanguage("java");
        empty.setSourceCode("   ");
        assertThrows(ValidationException.class, () -> validator.validateRequest(empty));

        ExecutionRequest nullByte = new ExecutionRequest();
        nullByte.setLanguage("c");
        nullByte.setSourceCode("int main() { return 0; }\0");
        assertThrows(SandboxSecurityException.class, () -> validator.validateRequest(nullByte));
    }

    @Test
    void blocksDangerousHostEscapeCallsInRestrictedMode() {
        assertThrows(SandboxSecurityException.class, () ->
                validator.validateForRestrictedLocalSandbox(
                        ProgrammingLanguage.PYTHON,
                        "import os\nos.system('whoami')"));

        assertThrows(SandboxSecurityException.class, () ->
                validator.validateForRestrictedLocalSandbox(
                        ProgrammingLanguage.JAVA,
                        "public class Main { public static void main(String[] a) throws Exception { Runtime.getRuntime().exec(\"cmd\"); } }"));

        assertThrows(SandboxSecurityException.class, () ->
                validator.validateForRestrictedLocalSandbox(
                        ProgrammingLanguage.JAVASCRIPT,
                        "const { exec } = require('child_process'); exec('dir');"));
    }
}
