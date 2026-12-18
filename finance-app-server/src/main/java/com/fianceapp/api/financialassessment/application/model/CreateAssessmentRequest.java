package com.fianceapp.api.financialassessment.application.model;

import java.time.LocalDate;

public record CreateAssessmentRequest(Long userId, LocalDate periodStart, LocalDate periodEnd) {
}
