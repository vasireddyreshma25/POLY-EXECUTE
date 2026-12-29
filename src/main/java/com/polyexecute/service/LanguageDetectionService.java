package com.polyexecute.service;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.polyexecute.exception.UnsupportedLanguageException;
import com.polyexecute.model.ProgrammingLanguage;

/**
 * Module: Language Detection
 * Resolves language identifiers/aliases to supported ProgrammingLanguage enums
 * and inspects Java source code for public class names and package declarations.
 */
@Service
public class LanguageDetectionService {

    private static final Pattern JAVA_PUBLIC_CLASS_PATTERN =
            Pattern.compile("\\bpublic\\s+(?:final\\s+|abstract\\s+)?class\\s+([A-Za-z_][A-Za-z0-9_]*)");

    private static final Pattern JAVA_ANY_CLASS_PATTERN =
            Pattern.compile("\\bclass\\s+([A-Za-z_][A-Za-z0-9_]*)");

    public ProgrammingLanguage detectLanguage(String rawLanguage) {
        if (rawLanguage == null || rawLanguage.isBlank()) {
            throw new UnsupportedLanguageException("");
        }
        String normalized = rawLanguage.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "c", "gcc" -> ProgrammingLanguage.C;
            case "cpp", "c++", "g++", "cxx" -> ProgrammingLanguage.CPP;
            case "java", "jdk" -> ProgrammingLanguage.JAVA;
            case "python", "python3", "py" -> ProgrammingLanguage.PYTHON;
            case "javascript", "js", "node", "nodejs" -> ProgrammingLanguage.JAVASCRIPT;
            default -> throw new UnsupportedLanguageException(rawLanguage);
        };
    }

    /**
     * Resolves the entry-point class name for Java programs so users can declare
     * either 'public class Main' or any custom public class name.
     */
    public String resolveJavaMainClassName(String sourceCode) {
        if (sourceCode == null) {
            return "Main";
        }
        Matcher publicMatcher = JAVA_PUBLIC_CLASS_PATTERN.matcher(sourceCode);
        if (publicMatcher.find()) {
            return publicMatcher.group(1);
        }
        Matcher anyClassMatcher = JAVA_ANY_CLASS_PATTERN.matcher(sourceCode);
        if (anyClassMatcher.find()) {
            return anyClassMatcher.group(1);
        }
        return "Main";
    }
}
