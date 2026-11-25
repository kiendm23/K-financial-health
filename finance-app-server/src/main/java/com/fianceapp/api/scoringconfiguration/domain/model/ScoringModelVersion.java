package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public final class ScoringModelVersion {
    private final Long id;
    private final String versionCode;
    private final String name;
    private final ScoringModelVersionStatus status;
    private final String description;
    private final LocalDateTime createdAt;
    private final LocalDateTime publishedAt;

    public ScoringModelVersion(String versionCode, String name, String description, LocalDateTime createdAt) {
        this(null, versionCode, name, ScoringModelVersionStatus.DRAFT, description, createdAt, null);
    }

    public ScoringModelVersion(Long id, String versionCode, String name, ScoringModelVersionStatus status,
                               String description, LocalDateTime createdAt, LocalDateTime publishedAt) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái phiên bản mô hình không được để trống");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Thời điểm tạo phiên bản mô hình không được để trống");
        }
        if (status == ScoringModelVersionStatus.PUBLISHED && publishedAt == null) {
            throw new IllegalArgumentException("Phiên bản đã công bố phải có thời điểm công bố");
        }
        if (status == ScoringModelVersionStatus.DRAFT && publishedAt != null) {
            throw new IllegalArgumentException("Bản nháp không được có thời điểm công bố");
        }
        this.id = id;
        this.versionCode = requireText(versionCode, "Mã phiên bản mô hình", 30);
        this.name = requireText(name, "Tên phiên bản mô hình", 255);
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
        this.publishedAt = publishedAt;
    }

    private static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " không được để trống");
        }
        if (value.codePointCount(0, value.length()) > maxLength) {
            throw new IllegalArgumentException(fieldName + " không được vượt quá " + maxLength + " ký tự");
        }
        return value;
    }
}
