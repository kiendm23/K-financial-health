package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.application.model.AssessmentInputsResponse.Month;
import com.fianceapp.api.financialassessment.domain.model.AssessmentBill;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AssessmentSnapshotResponse(Assessment assessment, List<Month> monthlyInputs, ReserveResponse reserve,
                                         List<AssessmentBill> bills) {
    public AssessmentSnapshotResponse {
        monthlyInputs = List.copyOf(monthlyInputs);
        bills = List.copyOf(bills);
    }

    public record Assessment(Long id, LocalDate periodStart, LocalDate periodEnd, AssessmentStatus status,
                             LocalDateTime dataCutoffAt, BigDecimal totalScore) {
    }
}
