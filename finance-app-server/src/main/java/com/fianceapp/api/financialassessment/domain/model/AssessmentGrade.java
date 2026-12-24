package com.fianceapp.api.financialassessment.domain.model;

import java.math.BigDecimal;

public enum AssessmentGrade {
    VERY_GOOD(80, "Rất tốt"),
    GOOD(60, "Tốt"),
    AVERAGE(40, "Trung bình"),
    NEEDS_IMPROVEMENT(20, "Cần cải thiện"),
    PRIORITY_IMPROVEMENT(0, "Cần ưu tiên cải thiện");

    private static final BigDecimal MAX_SCORE = BigDecimal.valueOf(100);

    private final BigDecimal minimum;
    private final String label;

    AssessmentGrade(int minimum, String label) {
        this.minimum = BigDecimal.valueOf(minimum);
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static AssessmentGrade fromRoundedScore(BigDecimal score) {
        if (score == null || score.signum() < 0 || score.compareTo(MAX_SCORE) > 0) {
            return null;
        }
        for (AssessmentGrade grade : values()) {
            if (score.compareTo(grade.minimum) >= 0) {
                return grade;
            }
        }
        return null;
    }
}
