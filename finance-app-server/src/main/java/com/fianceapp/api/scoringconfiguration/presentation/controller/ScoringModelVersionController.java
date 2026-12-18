package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringModelVersionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelVersionResponse;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelVersionValidationResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateScoringModelVersionRequest;
import com.fianceapp.api.scoringconfiguration.application.usecase.ScoringModelVersionUseCase;
import com.fianceapp.api.scoringconfiguration.application.usecase.ValidateScoringModelVersionUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateScoringModelVersionHttpRequest;
import com.fianceapp.api.scoringconfiguration.presentation.dto.UpdateScoringModelVersionHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/scoring-model-versions")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class ScoringModelVersionController {
    private final ScoringModelVersionUseCase versions;
    private final ValidateScoringModelVersionUseCase validation;

    public ScoringModelVersionController(ScoringModelVersionUseCase versions, ValidateScoringModelVersionUseCase validation) {
        this.versions = versions;
        this.validation = validation;
    }

    @PostMapping
    public ResponseEntity<ScoringModelVersionResponse> create(
            @Valid @RequestBody CreateScoringModelVersionHttpRequest request) {
        ScoringModelVersionResponse response = versions.create(new CreateScoringModelVersionRequest(
                request.getVersionCode(), request.getName(), request.getDescription()));
        return ResponseEntity.created(URI.create("/api/scoring-model-versions/" + response.getId())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ScoringModelVersionResponse>> getVersions(
            @RequestParam(name = "status", required = false) ScoringModelVersionStatus status) {
        return ResponseEntity.ok(versions.getVersions(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScoringModelVersionResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(versions.getById(id));
    }

    @GetMapping("/{id}/validation")
    public ResponseEntity<ScoringModelVersionValidationResponse> validate(@PathVariable("id") Long id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(validation.validate(id));
    }

    @PutMapping("/{id}/publication")
    public ResponseEntity<ScoringModelVersionResponse> publish(@PathVariable("id") Long id) {
        return ResponseEntity.ok(versions.publish(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ScoringModelVersionResponse> update(
            @PathVariable("id") Long id,
            @RequestBody UpdateScoringModelVersionHttpRequest request) {
        return ResponseEntity.ok(versions.update(new UpdateScoringModelVersionRequest(
                id, request.getVersionCode(), request.getName(), request.getDescription())));
    }
}
