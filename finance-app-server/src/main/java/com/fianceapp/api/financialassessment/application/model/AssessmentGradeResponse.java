package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.domain.model.AssessmentGrade;

import java.math.BigDecimal;

public record AssessmentGradeResponse(AssessmentGrade code, String label) {
    public static AssessmentGradeResponse fromRoundedScore(BigDecimal totalScore) {
        var grade = AssessmentGrade.fromRoundedScore(totalScore);
        return grade == null ? null : new AssessmentGradeResponse(grade, grade.label());
    }
}
