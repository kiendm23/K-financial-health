package com.fianceapp.api.airecommendation.application.model;

import java.math.BigDecimal;
import java.util.List;

public record RecommendationContext(List<Criterion> criteria) {
    public RecommendationContext {
        criteria = List.copyOf(criteria);
    }

    public record Criterion(String name, BigDecimal score, List<Indicator> indicators) {
        public Criterion {
            indicators = List.copyOf(indicators);
        }
    }

    public record Indicator(String code, String unit, BigDecimal numericValue, BigDecimal normalizedScore) {
    }
}
