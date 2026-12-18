package com.fianceapp.api.financialassessment.presentation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateAssessmentHttpRequest(
        @NotNull(message = "Ngày bắt đầu không được để trống") LocalDate periodStart,
        @NotNull(message = "Ngày kết thúc không được để trống") LocalDate periodEnd) {
}
