package com.polyexecute.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.polyexecute.model.ExecutionRequest;
import com.polyexecute.model.ExecutionResponse;
import com.polyexecute.model.SystemCapabilitiesResponse;
import com.polyexecute.service.CodeSubmissionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CodeExecutionController {

    private final CodeSubmissionService codeSubmissionService;

    public CodeExecutionController(CodeSubmissionService codeSubmissionService) {
        this.codeSubmissionService = codeSubmissionService;
    }

    @PostMapping("/execute")
    public ResponseEntity<ExecutionResponse> executeCode(@Valid @RequestBody ExecutionRequest request) {
        ExecutionResponse response = codeSubmissionService.submitAndExecute(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/system/capabilities")
    public ResponseEntity<SystemCapabilitiesResponse> getCapabilities() {
        return ResponseEntity.ok(codeSubmissionService.getSystemCapabilities());
    }
}
