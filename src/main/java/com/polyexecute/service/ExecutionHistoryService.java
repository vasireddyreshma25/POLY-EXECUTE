package com.polyexecute.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.polyexecute.configuration.PolyExecuteProperties;
import com.polyexecute.exception.HistoryNotFoundException;
import com.polyexecute.model.ExecutionHistory;
import com.polyexecute.model.ExecutionHistorySummary;
import com.polyexecute.model.ExecutionRequest;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.ProgrammingLanguage;
import com.polyexecute.repository.ExecutionHistoryRepository;

/**
 * Module: Execution History
 * Persists, retrieves, filters, and manages program execution history.
 */
@Service
public class ExecutionHistoryService {

    private final ExecutionHistoryRepository repository;
    private final PolyExecuteProperties properties;

    public ExecutionHistoryService(ExecutionHistoryRepository repository, PolyExecuteProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public ExecutionHistory recordExecution(
            ProgrammingLanguage language,
            ExecutionRequest request,
            ExecutionResponse response) {

        ExecutionHistory entry = new ExecutionHistory();
        entry.setLanguage(language.getId());
        entry.setLanguageDisplayName(language.getDisplayName());
        entry.setSourceCode(request.getSourceCode());
        entry.setStdinInput(request.getStdinInput() == null ? "" : request.getStdinInput());
        entry.setStdoutOutput(response.getStdout());
        entry.setErrorOutput(selectPrimaryError(response));
        entry.setStatus(response.getStatus());
        entry.setSuccess(response.isSuccess());
        entry.setExecutionTimeMs(response.getExecutionTimeMs());
        entry.setCompilationTimeMs(response.getCompilationTimeMs());
        entry.setSandboxMode(response.getSandboxMode());
        entry.setSummaryMessage(truncate(response.getMessage(), 250));
        entry.setExecutedAt(response.getExecutedAt());

        return repository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<ExecutionHistorySummary> getRecentHistory(String languageFilter, Integer limit) {
        int size = (limit != null && limit > 0 && limit <= 100)
                ? limit
                : properties.getHistory().getDefaultPageSize();
        PageRequest page = PageRequest.of(0, size);

        List<ExecutionHistory> records = (languageFilter != null && !languageFilter.isBlank())
                ? repository.findByLanguageOrderByExecutedAtDesc(languageFilter.trim().toLowerCase(), page)
                : repository.findAllByOrderByExecutedAtDesc(page);

        return records.stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExecutionHistory getHistoryDetail(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new HistoryNotFoundException(id));
    }

    @Transactional
    public void deleteHistoryItem(Long id) {
        if (!repository.existsById(id)) {
            throw new HistoryNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void clearAllHistory() {
        repository.deleteAll();
    }

    private ExecutionHistorySummary toSummary(ExecutionHistory entity) {
        return new ExecutionHistorySummary(
                entity.getId(),
                entity.getLanguage(),
                entity.getLanguageDisplayName(),
                entity.getStatus(),
                entity.isSuccess(),
                entity.getExecutionTimeMs(),
                entity.getSandboxMode(),
                entity.getSummaryMessage(),
                buildCodePreview(entity.getSourceCode()),
                entity.getExecutedAt());
    }

    private String selectPrimaryError(ExecutionResponse response) {
        if (response.getCompileError() != null && !response.getCompileError().isBlank()) {
            return response.getCompileError();
        }
        if (response.getRuntimeError() != null && !response.getRuntimeError().isBlank()) {
            return response.getRuntimeError();
        }
        return response.getStderr() == null ? "" : response.getStderr();
    }

    private String buildCodePreview(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        String singleLine = code.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .findFirst()
                .orElse("");
        return truncate(singleLine, 70);
    }

    private String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }
}
