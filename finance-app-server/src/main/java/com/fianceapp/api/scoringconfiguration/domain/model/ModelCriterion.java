package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public final class ModelCriterion {
    private final Long id;
    private final Long modelVersionId;
    private final Criterion criterion;
    private final Long scoringRuleId;
    private final BigDecimal weight;

    public ModelCriterion(Long modelVersionId, Criterion criterion, BigDecimal weight) {
        this(null, modelVersionId, criterion, null, weight);
    }

    public ModelCriterion(Long id, Long modelVersionId, Criterion criterion, Long scoringRuleId, BigDecimal weight) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID cấu hình tiêu chí phải lớn hơn 0");
        }
        if (modelVersionId == null || modelVersionId <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }
        if (criterion == null || criterion.getId() == null || criterion.getId() <= 0) {
            throw new IllegalArgumentException("Cấu hình phải tham chiếu đến tiêu chí đã tồn tại");
        }
        if (scoringRuleId != null && scoringRuleId <= 0) {
            throw new IllegalArgumentException("ID quy tắc chấm điểm phải lớn hơn 0");
        }
        if (weight != null) {
            if (weight.compareTo(BigDecimal.ZERO) <= 0 || weight.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException("Trọng số phải lớn hơn 0 và không vượt quá 1");
            }
            if (weight.stripTrailingZeros().scale() > 10) {
                throw new IllegalArgumentException("Trọng số chỉ được có tối đa 10 chữ số thập phân có nghĩa");
            }
        }
        this.id = id;
        this.modelVersionId = modelVersionId;
        this.criterion = criterion;
        this.scoringRuleId = scoringRuleId;
        this.weight = weight;
    }

    public Long getCriterionId() {
        return criterion.getId();
    }

    public ModelCriterion withWeight(BigDecimal weight) {
        return new ModelCriterion(id, modelVersionId, criterion, scoringRuleId, weight);
    }
}
