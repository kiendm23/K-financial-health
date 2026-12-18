package com.fianceapp.api.financialassessment.presentation.controller;

import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.financialassessment.application.model.AssessmentInputsResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentSnapshotResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentValidationResponse;
import com.fianceapp.api.financialassessment.application.model.CaptureInputsRequest;
import com.fianceapp.api.financialassessment.application.model.ConfirmMonthRequest;
import com.fianceapp.api.financialassessment.application.model.ReserveResponse;
import com.fianceapp.api.financialassessment.application.model.SaveReserveRequest;
import com.fianceapp.api.financialassessment.application.usecase.AssessmentInputUseCase;
import com.fianceapp.api.financialassessment.presentation.dto.CaptureInputsHttpRequest;
import com.fianceapp.api.financialassessment.presentation.dto.ConfirmMonthHttpRequest;
import com.fianceapp.api.financialassessment.presentation.dto.SaveReserveHttpRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/financial-assessments/{assessmentId}")
@PreAuthorize("isAuthenticated()")
public class AssessmentInputController {
    private final AssessmentInputUseCase inputs;

    public AssessmentInputController(AssessmentInputUseCase inputs) {
        this.inputs = inputs;
    }

    @GetMapping("/inputs")
    public ResponseEntity<AssessmentInputsResponse> getInputs(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId) {
        return ResponseEntity.ok(inputs.getInputs(requireUserId(principal), assessmentId));
    }

    @GetMapping("/validation")
    public ResponseEntity<AssessmentValidationResponse> validateInputs(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId) {
        return ResponseEntity.ok(inputs.validateInputs(requireUserId(principal), assessmentId));
    }

    @PutMapping("/input-snapshot")
    public ResponseEntity<AssessmentSnapshotResponse> captureInputs(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId,
            @Valid @RequestBody CaptureInputsHttpRequest request) {
        var capture = new CaptureInputsRequest(requireUserId(principal), assessmentId,
                request.confirmBillsComplete(), request.inputRevision());
        return ResponseEntity.ok(inputs.captureInputs(capture));
    }

    @GetMapping("/input-snapshot")
    public ResponseEntity<AssessmentSnapshotResponse> getInputSnapshot(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId) {
        return ResponseEntity.ok(inputs.getInputSnapshot(requireUserId(principal), assessmentId));
    }

    @GetMapping("/reserve")
    public ResponseEntity<ReserveResponse> getReserve(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId) {
        return ResponseEntity.ok(inputs.getReserve(requireUserId(principal), assessmentId));
    }

    @PutMapping("/monthly-inputs/{monthStart}")
    public ResponseEntity<Void> confirmMonth(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId,
            @PathVariable("monthStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate monthStart,
            @Valid @RequestBody ConfirmMonthHttpRequest request) {
        inputs.confirmMonth(new ConfirmMonthRequest(requireUserId(principal), assessmentId, monthStart,
                request.confirmed(), request.incomeAmount(), request.expenseAmount(), request.essentialExpenseAmount()));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/reserve")
    public ResponseEntity<ReserveResponse> saveReserve(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("assessmentId") Long assessmentId,
            @Valid @RequestBody SaveReserveHttpRequest request) {
        SaveReserveRequest command = new SaveReserveRequest(requireUserId(principal), assessmentId,
                request.availableReserveAmount(), request.balanceAsOfDate());
        return ResponseEntity.ok(inputs.saveReserve(command));
    }

    private Long requireUserId(AuthenticatedUser principal) {
        if (principal == null) {
            throw new AuthenticationCredentialsNotFoundException("Vui lòng đăng nhập để tiếp tục.");
        }
        return principal.id();
    }
}
