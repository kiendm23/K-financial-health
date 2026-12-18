package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.usecase.CriterionUseCase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.CriterionResponse;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateCriterionHttpRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/criteria")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class CriterionController {

    private final CriterionUseCase criterionUseCase;

    public CriterionController(CriterionUseCase criterionUseCase) {
        this.criterionUseCase = criterionUseCase;
    }

    @PostMapping
    public ResponseEntity<CriterionResponse> create(@RequestBody CreateCriterionHttpRequest httpRequest) {

        CreateCriterionRequest request = new CreateCriterionRequest(
                httpRequest.getCode(),
                httpRequest.getName(),
                httpRequest.getStatus(),
                httpRequest.getDescription()
        );

        CriterionResponse response = criterionUseCase.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping
    public ResponseEntity<List<CriterionResponse>> getCriteria(
            @RequestParam(required = false) ActivationStatus status
            ) {
        List<CriterionResponse> criteria = criterionUseCase.getCriteria(status);
        return ResponseEntity.ok(criteria);
    }
}
