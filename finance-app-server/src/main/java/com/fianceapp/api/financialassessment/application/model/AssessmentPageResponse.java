package com.fianceapp.api.financialassessment.application.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AssessmentPageResponse(List<Item> content, int page, int size,
                                     long totalElements, long totalPages) {
    public static AssessmentPageResponse from(AssessmentPage result, int page, int size) {
        var content = result.items().stream().map(Item::from).toList();
        return new AssessmentPageResponse(content, page, size, result.totalElements(),
                Math.ceilDiv(result.totalElements(), size));
    }

    public record Item(Long id, LocalDate periodStart, LocalDate periodEnd, AssessmentStatus status,
                       LocalDateTime completedAt, BigDecimal totalScore) {
        @JsonProperty("grade")
        public AssessmentGradeResponse grade() {
            return status == AssessmentStatus.COMPLETED
                    ? AssessmentGradeResponse.fromRoundedScore(totalScore)
                    : null;
        }

        private static Item from(FinancialAssessment assessment) {
            BigDecimal score = assessment.getTotalScore();
            BigDecimal roundedScore = score == null ? null : score.setScale(0, RoundingMode.HALF_UP);
            return new Item(assessment.getId(), assessment.getPeriodStart(), assessment.getPeriodEnd(),
                    assessment.getStatus(), assessment.getCompletedAt(), roundedScore);
        }
    }
}
