package com.polyexecute.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.polyexecute.model.ExecutionHistory;
import com.polyexecute.model.ExecutionHistorySummary;
import com.polyexecute.service.ExecutionHistoryService;

@RestController
@RequestMapping("/api/history")
public class ExecutionHistoryController {

    private final ExecutionHistoryService historyService;

    public ExecutionHistoryController(ExecutionHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<List<ExecutionHistorySummary>> getHistory(
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getRecentHistory(language, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExecutionHistory> getHistoryDetail(@PathVariable Long id) {
        return ResponseEntity.ok(historyService.getHistoryDetail(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteHistoryItem(@PathVariable Long id) {
        historyService.deleteHistoryItem(id);
        return ResponseEntity.ok(Map.of("message", "Execution history entry deleted."));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> clearHistory() {
        historyService.clearAllHistory();
        return ResponseEntity.ok(Map.of("message", "All execution history cleared."));
    }
}
