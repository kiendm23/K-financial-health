package com.fianceapp.api.airecommendation.application.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class AssessmentExplanation {
    private AssessmentExplanation() {
    }

    public static String from(RecommendationContext context) {
        var ranked = context.criteria().stream()
                .filter(criterion -> criterion.score() != null && criterion.name() != null
                        && !criterion.name().isBlank())
                .sorted(Comparator.comparing(RecommendationContext.Criterion::score).reversed())
                .toList();

        List<String> sentences = new ArrayList<>();
        if (ranked.size() == 1) {
            sentences.add("Tiêu chí %s đạt %s/100 điểm trong kỳ này."
                    .formatted(ranked.getFirst().name(), number(ranked.getFirst().score())));
        } else if (ranked.size() > 1) {
            var strongest = ranked.getFirst();
            var weakest = ranked.getLast();
            if (strongest.score().compareTo(weakest.score()) == 0) {
                sentences.add("Các tiêu chí trong kỳ cùng đạt %s/100 điểm.".formatted(number(strongest.score())));
            } else {
                var next = ranked.get(1);
                if (next.score().compareTo(weakest.score()) > 0) {
                    sentences.add("Các tiêu chí nổi bật trong kỳ gồm %s và %s."
                            .formatted(withScore(strongest), withScore(next)));
                } else {
                    sentences.add("Tiêu chí có điểm cao nhất trong kỳ là %s.".formatted(withScore(strongest)));
                }
                boolean tied = ranked.get(ranked.size() - 2).score().compareTo(weakest.score()) == 0;
                String priority = tied ? "Một trong các tiêu chí có điểm thấp nhất là " : "Tiêu chí có điểm thấp nhất là ";
                sentences.add(priority + withScore(weakest) + ".");
            }
        }

        value(context, "RM", "MONTH").ifPresent(months ->
                sentences.add("Quỹ dự phòng hiện tương đương %s tháng chi phí thiết yếu.".formatted(number(months))));
        value(context, "DR", "PERCENT", "%").filter(rate -> rate.signum() > 0
                        && rate.compareTo(BigDecimal.valueOf(100)) <= 0)
                .ifPresent(rate -> sentences.add("Trong kỳ, %s%% số tháng có chi tiêu vượt thu nhập."
                        .formatted(number(rate))));
        return sentences.isEmpty() ? "Kỳ này chưa có đủ thông tin để diễn giải chi tiết." : String.join(" ", sentences);
    }

    private static Optional<BigDecimal> value(RecommendationContext context, String code, String... units) {
        var acceptedUnits = List.of(units);
        return context.criteria().stream()
                .flatMap(criterion -> criterion.indicators().stream())
                .filter(indicator -> code.equals(indicator.code()) && indicator.unit() != null
                        && acceptedUnits.contains(indicator.unit()) && indicator.numericValue() != null
                        && indicator.numericValue().signum() >= 0)
                .map(RecommendationContext.Indicator::numericValue)
                .findFirst();
    }

    private static String withScore(RecommendationContext.Criterion criterion) {
        return "%s (%s/100)".formatted(criterion.name(), number(criterion.score()));
    }

    private static String number(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
