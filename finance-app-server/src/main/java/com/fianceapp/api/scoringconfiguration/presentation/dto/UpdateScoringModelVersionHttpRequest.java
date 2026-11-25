package com.fianceapp.api.scoringconfiguration.presentation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateScoringModelVersionHttpRequest {
    // Không gửi hoặc gửi null thì giữ nguyên; description chuỗi rỗng để xóa nội dung.
    private String versionCode;
    private String name;
    private String description;
}
