package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringRulePointRequest;
import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringRuleRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringRuleResponse;
import com.fianceapp.api.scoringconfiguration.application.usecase.ScoringRuleUseCase;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateScoringRuleHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/scoring-rules")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class ScoringRuleController {
    private final ScoringRuleUseCase rules;

    public ScoringRuleController(ScoringRuleUseCase rules) {
        this.rules = rules;
    }

    @PostMapping
    public ResponseEntity<ScoringRuleResponse> create(@Valid @RequestBody CreateScoringRuleHttpRequest request) {
        List<CreateScoringRulePointRequest> points = request.getPoints() == null ? null : request.getPoints().stream()
                .map(point -> new CreateScoringRulePointRequest(
                        point.getInputValue(),
                        point.getScoreValue()))
                .toList();

        ScoringRuleResponse response = rules.create(new CreateScoringRuleRequest(
                request.getCode(),
                request.getVersion(),
                request.getRuleType(),
                request.getImplementationKey(),
                request.getParameters(),
                request.getDescription(),
                points));

        return ResponseEntity.created(URI.create("/api/scoring-rules/" + response.getId())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ScoringRuleResponse>> getAll() {
        return ResponseEntity.ok(rules.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScoringRuleResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(rules.getById(id));
    }
}
