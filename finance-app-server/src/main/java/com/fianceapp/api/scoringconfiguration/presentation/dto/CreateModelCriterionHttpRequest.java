package com.fianceapp.api.scoringconfiguration.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateModelCriterionHttpRequest {
    @NotNull(message = "ID tiêu chí không được để trống")
    @Positive(message = "ID tiêu chí phải lớn hơn 0")
    private Long criterionId;

    private BigDecimal weight;

    @Positive(message = "ID quy tắc chấm điểm phải lớn hơn 0")
    private Long scoringRuleId;
}
