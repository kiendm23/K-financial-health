package com.fianceapp.api.financialassessment.application.model;

public record CaptureInputsRequest(Long userId, Long assessmentId, boolean confirmBillsComplete, String inputRevision) {
}
