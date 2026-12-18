package com.fianceapp.api.financialassessment.presentation.controller;

import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.financialassessment.application.model.AssessmentPageResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentResponse;
import com.fianceapp.api.financialassessment.application.model.CreateAssessmentRequest;
import com.fianceapp.api.financialassessment.application.usecase.FinancialAssessmentUseCase;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.presentation.dto.CreateAssessmentHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/financial-assessments")
@PreAuthorize("isAuthenticated()")
public class FinancialAssessmentController {
    private final FinancialAssessmentUseCase assessments;

    public FinancialAssessmentController(FinancialAssessmentUseCase assessments) {
        this.assessments = assessments;
    }

    @PostMapping
    public ResponseEntity<AssessmentResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateAssessmentHttpRequest request) {

        CreateAssessmentRequest command = new CreateAssessmentRequest(
                requireUserId(principal),
                request.periodStart(),
                request.periodEnd()
        );

        AssessmentResponse response = assessments.create(command);

        return ResponseEntity.created(
                URI.create("/api/financial-assessments/" + response.id()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<AssessmentPageResponse> getAssessments(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(name = "status", required = false) AssessmentStatus status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(assessments.getAssessments(requireUserId(principal), status, page, size));
    }

    @GetMapping("/{assessmentId}")
    public ResponseEntity<AssessmentResponse> getById(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId) {
        return ResponseEntity.ok(assessments.getById(requireUserId(principal), assessmentId));
    }

    private Long requireUserId(AuthenticatedUser principal) {
        if (principal == null) {
            throw new AuthenticationCredentialsNotFoundException("Vui lòng đăng nhập để tiếp tục.");
        }
        return principal.id();
    }
}
