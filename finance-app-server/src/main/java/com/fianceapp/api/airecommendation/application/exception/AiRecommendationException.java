package com.fianceapp.api.airecommendation.application.exception;

public class AiRecommendationException extends RuntimeException {
    public enum Reason {
        RECOMMENDATION_NOT_FOUND("Kỳ đánh giá chưa có gợi ý cải thiện."),
        RECOMMENDATION_IN_PROGRESS("Gợi ý cho kỳ này đang được tạo. Vui lòng thử lại sau."),
        RECOMMENDATION_UNAVAILABLE("Dịch vụ gợi ý đang tạm gián đoạn. Vui lòng thử lại sau."),
        RECOMMENDATION_INVALID_RESPONSE("Không nhận được gợi ý hợp lệ. Vui lòng thử lại.");

        private final String message;

        Reason(String message) {
            this.message = message;
        }
    }

    private final Reason reason;

    public AiRecommendationException(Reason reason) {
        super(reason.message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
