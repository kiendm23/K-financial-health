package com.fianceapp.api.financialassessment.application.model;

import java.util.List;

public record AssessmentPageResponse(List<AssessmentResponse> content, int page, int size,
                                     long totalElements, long totalPages) {
    public static AssessmentPageResponse from(AssessmentPage result, int page, int size) {
        var content = result.items().stream().map(AssessmentResponse::from).toList();
        return new AssessmentPageResponse(content, page, size, result.totalElements(),
                Math.ceilDiv(result.totalElements(), size));
    }
}
