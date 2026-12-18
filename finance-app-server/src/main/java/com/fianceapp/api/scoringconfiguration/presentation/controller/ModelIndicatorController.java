package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.model.CreateModelIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ModelIndicatorResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateModelIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.usecase.ModelIndicatorUseCase;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateModelIndicatorHttpRequest;
import com.fianceapp.api.scoringconfiguration.presentation.dto.UpdateModelIndicatorHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/scoring-model-versions/{modelVersionId}/model-criteria/{modelCriterionId}/model-indicators")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class ModelIndicatorController {
    private final ModelIndicatorUseCase configurations;

    public ModelIndicatorController(ModelIndicatorUseCase configurations) {
        this.configurations = configurations;
    }

    @PostMapping
    public ResponseEntity<ModelIndicatorResponse> create(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId,
            @Valid @RequestBody CreateModelIndicatorHttpRequest request) {
        ModelIndicatorResponse response = configurations.create(new CreateModelIndicatorRequest(
                modelVersionId, modelCriterionId, request.getIndicatorId(), request.getFormulaId(),
                request.getScoringRuleId(), request.getFormulaParameters()));
        return ResponseEntity.created(URI.create(basePath(modelVersionId, modelCriterionId) + "/" + response.getId()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ModelIndicatorResponse>> getByModelCriterionId(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId) {
        return ResponseEntity.ok(configurations.getByModelCriterionId(modelVersionId, modelCriterionId));
    }

    @GetMapping("/{modelIndicatorId}")
    public ResponseEntity<ModelIndicatorResponse> getById(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId,
            @PathVariable("modelIndicatorId") Long modelIndicatorId) {
        return ResponseEntity.ok(configurations.getById(modelVersionId, modelCriterionId, modelIndicatorId));
    }

    @PatchMapping("/{modelIndicatorId}")
    public ResponseEntity<ModelIndicatorResponse> update(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId,
            @PathVariable("modelIndicatorId") Long modelIndicatorId,
            @RequestBody UpdateModelIndicatorHttpRequest request) {
        return ResponseEntity.ok(configurations.update(new UpdateModelIndicatorRequest(
                modelVersionId, modelCriterionId, modelIndicatorId,
                request.getFormulaId(), request.isFormulaIdProvided(),
                request.getScoringRuleId(), request.isScoringRuleIdProvided(),
                request.getFormulaParameters(), request.isFormulaParametersProvided())));
    }

    @DeleteMapping("/{modelIndicatorId}")
    public ResponseEntity<Void> delete(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId,
            @PathVariable("modelIndicatorId") Long modelIndicatorId) {
        configurations.delete(modelVersionId, modelCriterionId, modelIndicatorId);
        return ResponseEntity.noContent().build();
    }

    private static String basePath(Long modelVersionId, Long modelCriterionId) {
        return "/api/scoring-model-versions/" + modelVersionId + "/model-criteria/" + modelCriterionId + "/model-indicators";
    }
}
