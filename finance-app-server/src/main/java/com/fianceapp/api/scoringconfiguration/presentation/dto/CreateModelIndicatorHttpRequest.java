package com.fianceapp.api.scoringconfiguration.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class CreateModelIndicatorHttpRequest {
    @NotNull(message = "ID đặc trưng không được để trống")
    @Positive(message = "ID đặc trưng phải lớn hơn 0")
    private Long indicatorId;

    @NotNull(message = "ID công thức không được để trống")
    @Positive(message = "ID công thức phải lớn hơn 0")
    private Long formulaId;

    @Positive(message = "ID quy tắc chấm điểm phải lớn hơn 0")
    private Long scoringRuleId;

    private Map<String, Object> formulaParameters;
}
