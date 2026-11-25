package com.fianceapp.api.scoringconfiguration.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateScoringModelVersionHttpRequest {
    // Domain kiểm tra độ dài theo Unicode code point.
    @NotBlank(message = "Mã phiên bản mô hình không được để trống")
    private String versionCode;

    @NotBlank(message = "Tên phiên bản mô hình không được để trống")
    private String name;

    private String description;
}
