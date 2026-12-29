package com.polyexecute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.polyexecute.exception.UnsupportedLanguageException;
import com.polyexecute.model.ProgrammingLanguage;
import com.polyexecute.service.LanguageDetectionService;

class LanguageDetectionServiceTest {

    private final LanguageDetectionService service = new LanguageDetectionService();

    @Test
    void detectsAllSupportedLanguagesAndAliases() {
        assertEquals(ProgrammingLanguage.C, service.detectLanguage("c"));
        assertEquals(ProgrammingLanguage.CPP, service.detectLanguage("cpp"));
        assertEquals(ProgrammingLanguage.CPP, service.detectLanguage("C++"));
        assertEquals(ProgrammingLanguage.JAVA, service.detectLanguage("java"));
        assertEquals(ProgrammingLanguage.PYTHON, service.detectLanguage("python"));
        assertEquals(ProgrammingLanguage.PYTHON, service.detectLanguage("py"));
        assertEquals(ProgrammingLanguage.JAVASCRIPT, service.detectLanguage("javascript"));
        assertEquals(ProgrammingLanguage.JAVASCRIPT, service.detectLanguage("node"));
    }

    @Test
    void throwsOnUnsupportedLanguage() {
        assertThrows(UnsupportedLanguageException.class, () -> service.detectLanguage("ruby"));
        assertThrows(UnsupportedLanguageException.class, () -> service.detectLanguage("  "));
    }

    @Test
    void extractsJavaPublicClassName() {
        String code = """
                import java.util.*;
                public class HelloWorld {
                    public static void main(String[] args) {}
                }
                """;
        assertEquals("HelloWorld", service.resolveJavaMainClassName(code));
    }
}
