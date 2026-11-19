package com.fianceapp.api.scoringconfiguration.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class CreateFormulaHttpRequest {
    @NotBlank(message = "Mã công thức không được để trống")
    private String code;

    @NotNull(message = "Phiên bản công thức không được để trống")
    @Min(value = 1, message = "Phiên bản công thức phải lớn hơn hoặc bằng 1")
    private Integer version = 1;

    @NotBlank(message = "Biểu thức công thức không được để trống")
    private String expression;

    @NotBlank(message = "Mã xử lý công thức không được để trống")
    private String implementationKey;

    @NotNull(message = "Schema đầu vào không được để trống")
    private Map<String, Object> inputSchema;

    private String description;
}
