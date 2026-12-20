package com.fianceapp.api.financialassessment.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public final class FinancialAssessment {
    private final Long id;
    private final Long userId;
    private final Long modelVersionId;
    private final LocalDate periodStart;
    private final LocalDate periodEnd;
    private final LocalDateTime dataCutoffAt;
    private final AssessmentStatus status;
    private final BigDecimal totalScore;
    private final LocalDateTime createdAt;
    private final LocalDateTime completedAt;

    public FinancialAssessment(Long userId, Long modelVersionId, LocalDate periodStart,
                               LocalDate periodEnd, LocalDateTime createdAt) {
        this(null, userId, modelVersionId, periodStart, periodEnd, createdAt,
                AssessmentStatus.PENDING, null, createdAt, null);
    }

    public FinancialAssessment(Long id, Long userId, Long modelVersionId, LocalDate periodStart,
                               LocalDate periodEnd, LocalDateTime dataCutoffAt, AssessmentStatus status,
                               BigDecimal totalScore, LocalDateTime createdAt, LocalDateTime completedAt) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID kỳ đánh giá phải lớn hơn 0");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
        if (modelVersionId == null || modelVersionId <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }
        validatePeriod(periodStart, periodEnd);
        if (createdAt == null || dataCutoffAt == null || status == null) {
            throw new IllegalArgumentException("Kỳ đánh giá thiếu thời điểm tạo, mốc dữ liệu hoặc trạng thái");
        }
        if (id == null && (status != AssessmentStatus.PENDING || totalScore != null || completedAt != null)) {
            throw new IllegalArgumentException("Kỳ mới phải ở trạng thái PENDING và chưa có kết quả");
        }
        if (totalScore != null && (totalScore.signum() < 0 || totalScore.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new IllegalArgumentException("Điểm tổng phải nằm trong khoảng từ 0 đến 100");
        }
        this.id = id;
        this.userId = userId;
        this.modelVersionId = modelVersionId;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.dataCutoffAt = dataCutoffAt;
        this.status = status;
        this.totalScore = totalScore;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public FinancialAssessment withDataCutoffAt(LocalDateTime cutoff) {
        return new FinancialAssessment(id, userId, modelVersionId, periodStart, periodEnd, cutoff, status,
                totalScore, createdAt, completedAt);
    }

    public FinancialAssessment completeScoring(BigDecimal score, LocalDateTime scoredAt) {
        if (id == null || status != AssessmentStatus.PENDING || score == null || scoredAt == null) {
            throw new IllegalArgumentException("Cần kỳ đang chờ đánh giá, điểm tổng và thời điểm hoàn tất");
        }
        return new FinancialAssessment(id, userId, modelVersionId, periodStart, periodEnd, dataCutoffAt,
                AssessmentStatus.COMPLETED, score, createdAt, scoredAt);
    }

    public static void validatePeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không được để trống");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Ngày kết thúc không được trước ngày bắt đầu");
        }
        if (start.getYear() < 1000 || end.getYear() > 9999) {
            throw new IllegalArgumentException("Kỳ đánh giá phải thuộc khoảng 1000-01-01 đến 9999-12-31");
        }
    }
}
