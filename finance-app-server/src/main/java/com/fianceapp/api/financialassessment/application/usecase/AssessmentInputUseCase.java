package com.fianceapp.api.financialassessment.application.usecase;

import com.fianceapp.api.financialassessment.application.model.AssessmentInputsResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentSnapshotResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentValidationResponse;
import com.fianceapp.api.financialassessment.application.model.CapturedAssessmentInputs;
import com.fianceapp.api.financialassessment.application.model.CaptureInputsRequest;
import com.fianceapp.api.financialassessment.application.model.ConfirmMonthRequest;
import com.fianceapp.api.financialassessment.application.model.ReserveResponse;
import com.fianceapp.api.financialassessment.application.model.SaveReserveRequest;

public interface AssessmentInputUseCase {
    void confirmMonth(ConfirmMonthRequest request);

    AssessmentInputsResponse getInputs(Long userId, Long assessmentId);
    AssessmentValidationResponse validateInputs(Long userId, Long assessmentId);
    AssessmentSnapshotResponse captureInputs(CaptureInputsRequest request);
    AssessmentSnapshotResponse getInputSnapshot(Long userId, Long assessmentId);
    CapturedAssessmentInputs getCapturedInputs(Long userId, Long assessmentId);

    ReserveResponse getReserve(Long userId, Long assessmentId);

    ReserveResponse saveReserve(SaveReserveRequest request);
}
