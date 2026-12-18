package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.model.CreateIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.model.IndicatorResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.usecase.IndicatorUseCase;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateIndicatorHttpRequest;
import com.fianceapp.api.scoringconfiguration.presentation.dto.UpdateIndicatorHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/criteria/{criterionId}/indicators")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class IndicatorController {

    private final IndicatorUseCase indicatorUseCase;


    public IndicatorController(IndicatorUseCase indicatorUseCase) {
        this.indicatorUseCase = indicatorUseCase;
    }



    @PostMapping
    public ResponseEntity<IndicatorResponse> create(
            @PathVariable("criterionId") Long criterionId,
            @Valid @RequestBody CreateIndicatorHttpRequest httpRequest) {
        CreateIndicatorRequest request = new CreateIndicatorRequest(
                criterionId,
                httpRequest.getCode(),
                httpRequest.getName(),
                httpRequest.getUnit(),
                httpRequest.getValueType(),
                httpRequest.getMeasurementRole(),
                httpRequest.getDescription()
        );
        IndicatorResponse response = indicatorUseCase.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<IndicatorResponse>> getByCriterionId(
            @PathVariable("criterionId") Long criterionId) {
        List<IndicatorResponse> indicators = indicatorUseCase.getByCriterionId(criterionId);
        return ResponseEntity.ok(indicators);
    }

    @PatchMapping("/{indicatorId}")
    public ResponseEntity<IndicatorResponse> update(
            @PathVariable("criterionId") Long criterionId,
            @PathVariable("indicatorId") Long indicatorId,
            @RequestBody UpdateIndicatorHttpRequest httpRequest) {
        UpdateIndicatorRequest request = new UpdateIndicatorRequest(
                criterionId,
                indicatorId,
                httpRequest.getCode(),
                httpRequest.getName(),
                httpRequest.getUnit(),
                httpRequest.getValueType(),
                httpRequest.getMeasurementRole(),
                httpRequest.getDescription()
        );
        return ResponseEntity.ok(indicatorUseCase.update(request));
    }
}
