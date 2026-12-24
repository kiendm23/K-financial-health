package com.fianceapp.api.airecommendation.domain.model;

public record RecommendationSuggestion(String title, String reason, String action) {
    public RecommendationSuggestion {
        if (title == null || title.isBlank() || reason == null || reason.isBlank()
                || action == null || action.isBlank()) {
            throw new IllegalArgumentException("Gợi ý phải có tiêu đề, lý do và hành động");
        }
    }
}
