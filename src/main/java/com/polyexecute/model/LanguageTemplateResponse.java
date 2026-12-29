package com.polyexecute.model;

import java.util.List;

public record LanguageTemplateResponse(
        String id,
        String displayName,
        String extension,
        String editorMode,
        boolean compiled,
        boolean locallyAvailable,
        String defaultTemplate,
        List<ProgrammingLanguage.SampleProgram> samples
) {
}
