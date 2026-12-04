package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRuleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class CreateScoringRuleHttpRequest {
    @NotBlank(message = "Mã quy tắc không được để trống")
    private String code;

    @NotNull(message = "Phiên bản quy tắc không được để trống")
    @Min(value = 1, message = "Phiên bản quy tắc phải lớn hơn hoặc bằng 1")
    private Integer version = 1;

    @NotNull(message = "Loại quy tắc không được để trống")
    private ScoringRuleType ruleType;

    @NotBlank(message = "Mã xử lý quy tắc không được để trống")
    private String implementationKey;

    private Map<String, Object> parameters;
    private String description;

    // Domain kiểm tra theo loại: nội suy cần >=2 điểm, rule tiêu chí không có điểm neo.
    private List<@NotNull(message = "Điểm neo không được null") @Valid CreateScoringRulePointHttpRequest> points;
}
