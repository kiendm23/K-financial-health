package com.fianceapp.api.scoringconfiguration.presentation.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateScoringRulePointHttpRequest {
    @NotNull(message = "Giá trị đầu vào của điểm neo không được để trống")
    private BigDecimal inputValue;

    @NotNull(message = "Điểm số của điểm neo không được để trống")
    @DecimalMin(value = "0", message = "Điểm số không được nhỏ hơn 0")
    @DecimalMax(value = "100", message = "Điểm số không được lớn hơn 100")
    private BigDecimal scoreValue;
}
