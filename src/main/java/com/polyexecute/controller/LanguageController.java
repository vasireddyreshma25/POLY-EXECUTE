package com.polyexecute.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.polyexecute.configuration.SandboxConfig;
import com.polyexecute.model.LanguageTemplateResponse;
import com.polyexecute.model.ProgrammingLanguage;
import com.polyexecute.service.LanguageDetectionService;

@RestController
@RequestMapping("/api/languages")
public class LanguageController {

    private final LanguageDetectionService languageDetectionService;
    private final SandboxConfig sandboxConfig;

    public LanguageController(LanguageDetectionService languageDetectionService, SandboxConfig sandboxConfig) {
        this.languageDetectionService = languageDetectionService;
        this.sandboxConfig = sandboxConfig;
    }

    @GetMapping
    public ResponseEntity<List<LanguageTemplateResponse>> listLanguages() {
        List<LanguageTemplateResponse> responses = Arrays.stream(ProgrammingLanguage.values())
                .map(this::toTemplateResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{language}/template")
    public ResponseEntity<LanguageTemplateResponse> getTemplate(@PathVariable String language) {
        ProgrammingLanguage resolved = languageDetectionService.detectLanguage(language);
        return ResponseEntity.ok(toTemplateResponse(resolved));
    }

    private LanguageTemplateResponse toTemplateResponse(ProgrammingLanguage lang) {
        boolean available = sandboxConfig.isDockerAvailable()
                || sandboxConfig.isLanguageLocallyAvailable(lang);
        return new LanguageTemplateResponse(
                lang.getId(),
                lang.getDisplayName(),
                lang.getExtension(),
                lang.getEditorMode(),
                lang.isCompiled(),
                available,
                lang.getDefaultTemplate(),
                lang.getSamples());
    }
}
