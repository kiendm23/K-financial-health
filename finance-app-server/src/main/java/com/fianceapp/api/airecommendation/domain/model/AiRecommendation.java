package com.fianceapp.api.airecommendation.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record AiRecommendation(Long id, long assessmentId, String modelName, String promptVersion,
                               AiRecommendationStatus status, List<RecommendationSuggestion> suggestions,
                               LocalDateTime createdAt, LocalDateTime completedAt) {
    public AiRecommendation {
        if ((id != null && id <= 0) || assessmentId <= 0) {
            throw new IllegalArgumentException("ID bản ghi và ID kỳ đánh giá phải lớn hơn 0");
        }
        if (modelName == null || modelName.isBlank() || modelName.length() > 150
                || promptVersion == null || promptVersion.isBlank() || promptVersion.length() > 50) {
            throw new IllegalArgumentException("Tên model và phiên bản prompt phải hợp lệ");
        }
        Objects.requireNonNull(status, "Trạng thái gợi ý");
        Objects.requireNonNull(createdAt, "Thời điểm tạo gợi ý");
        suggestions = List.copyOf(suggestions);
        if ((status == AiRecommendationStatus.COMPLETED || status == AiRecommendationStatus.FAILED)
                && completedAt == null) {
            throw new IllegalArgumentException("Lần sinh gợi ý đã kết thúc phải có thời điểm kết thúc");
        }
        if (status == AiRecommendationStatus.COMPLETED && suggestions.isEmpty()) {
            throw new IllegalArgumentException("Gợi ý đã hoàn thành phải có nội dung");
        }
    }

    public static AiRecommendation start(long assessmentId, String modelName, String promptVersion,
                                         LocalDateTime createdAt) {
        return new AiRecommendation(null, assessmentId, modelName, promptVersion, AiRecommendationStatus.PROCESSING,
                List.of(), createdAt, null);
    }

    public AiRecommendation complete(List<RecommendationSuggestion> suggestions, LocalDateTime completedAt) {
        return finish(AiRecommendationStatus.COMPLETED, suggestions, completedAt);
    }

    public AiRecommendation fail(LocalDateTime completedAt) {
        return finish(AiRecommendationStatus.FAILED, List.of(), completedAt);
    }

    private AiRecommendation finish(AiRecommendationStatus nextStatus, List<RecommendationSuggestion> suggestions,
                                    LocalDateTime completedAt) {
        if (status != AiRecommendationStatus.PROCESSING) {
            throw new IllegalStateException("Chỉ có thể kết thúc lần tạo gợi ý đang xử lý");
        }
        return new AiRecommendation(id, assessmentId, modelName, promptVersion, nextStatus, suggestions, createdAt,
                completedAt);
    }
}
