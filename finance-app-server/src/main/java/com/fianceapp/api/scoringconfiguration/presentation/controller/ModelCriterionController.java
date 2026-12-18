package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.model.CreateModelCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ModelCriterionResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateModelCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.usecase.ModelCriterionUseCase;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateModelCriterionHttpRequest;
import com.fianceapp.api.scoringconfiguration.presentation.dto.UpdateModelCriterionHttpRequest;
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
@RequestMapping("/api/scoring-model-versions/{modelVersionId}/model-criteria")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class ModelCriterionController {
    private final ModelCriterionUseCase configurations;

    public ModelCriterionController(ModelCriterionUseCase configurations) {
        this.configurations = configurations;
    }

    @PostMapping
    public ResponseEntity<ModelCriterionResponse> create(
            @PathVariable("modelVersionId") Long modelVersionId,
            @Valid @RequestBody CreateModelCriterionHttpRequest request) {
        ModelCriterionResponse response = configurations.create(new CreateModelCriterionRequest(
                modelVersionId,
                request.getCriterionId(),
                request.getWeight(),
                request.getScoringRuleId()
        ));
        return ResponseEntity.created(URI
                .create("/api/scoring-model-versions/" + modelVersionId + "/model-criteria/" + response.getId()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ModelCriterionResponse>> getByModelVersionId(
            @PathVariable("modelVersionId") Long modelVersionId) {
        return ResponseEntity.ok(configurations.getByModelVersionId(modelVersionId));
    }

    @GetMapping("/{modelCriterionId}")
    public ResponseEntity<ModelCriterionResponse> getById(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId) {
        return ResponseEntity.ok(configurations.getById(modelVersionId, modelCriterionId));
    }

    @PatchMapping("/{modelCriterionId}")
    public ResponseEntity<ModelCriterionResponse> update(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId,
            @RequestBody UpdateModelCriterionHttpRequest request) {
        return ResponseEntity.ok(configurations.update(new UpdateModelCriterionRequest(
                modelVersionId, modelCriterionId, request.getWeight(), request.isWeightProvided(),
                request.getScoringRuleId(), request.isScoringRuleIdProvided())));
    }

    @DeleteMapping("/{modelCriterionId}")
    public ResponseEntity<Void> delete(
            @PathVariable("modelVersionId") Long modelVersionId,
            @PathVariable("modelCriterionId") Long modelCriterionId) {
        configurations.delete(modelVersionId, modelCriterionId);
        return ResponseEntity.noContent().build();
    }
}
