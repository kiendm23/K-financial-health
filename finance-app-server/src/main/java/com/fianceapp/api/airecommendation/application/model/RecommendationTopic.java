package com.fianceapp.api.airecommendation.application.model;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public enum RecommendationTopic {
    CASH_FLOW("Cân đối thu–chi", "Xem lại chi ngoài thiết yếu hoặc dành trước một phần tiền còn dư"),
    RESERVE("Dự phòng tài chính", "Dành riêng khoản dư sau chi thiết yếu để bổ sung quỹ dự phòng"),
    BILL_PAYMENTS("Thanh toán đúng hạn", "Xem ngày đến hạn và đặt nhắc lịch thanh toán hóa đơn"),
    INCOME_STABILITY("Ổn định ngân sách theo thu nhập", "Lập ngân sách chi thiết yếu khi thu nhập dao động"),
    GENERAL("Rà soát ngân sách", "Đối chiếu các khoản thu và chi để chuẩn bị ngân sách kỳ tới");

    private static final Map<String, RecommendationTopic> BY_INDICATOR = Map.of(
            "SR", CASH_FLOW, "DR", CASH_FLOW, "RM", RESERVE, "OTR", BILL_PAYMENTS, "CVI", INCOME_STABILITY);

    private final String title;
    private final String description;

    RecommendationTopic(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public static List<RecommendationTopic> select(RecommendationContext context) {
        var topics = context.criteria().stream()
                .filter(criterion -> criterion.score() != null)
                .sorted(Comparator.comparing(RecommendationContext.Criterion::score))
                .flatMap(criterion -> criterion.indicators().stream()
                        .filter(indicator -> indicator.normalizedScore() != null)
                        .sorted(Comparator.comparing(RecommendationContext.Indicator::normalizedScore)))
                .filter(indicator -> indicator.code() != null && BY_INDICATOR.containsKey(indicator.code()))
                .map(indicator -> BY_INDICATOR.get(indicator.code()))
                .distinct()
                .limit(3)
                .toList();
        return topics.isEmpty() ? List.of(GENERAL) : topics;
    }
}
