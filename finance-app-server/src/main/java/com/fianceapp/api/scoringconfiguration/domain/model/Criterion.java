package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

@Getter
public final class Criterion {
    private final Long id;
    private final String code;
    private final String name;
    private final ActivationStatus status;
    private final String description;

    public Criterion(String code, String name, ActivationStatus status, String description) {
        this(null, code, name, status == null ? ActivationStatus.ACTIVE : status, description);
    }

    public Criterion(
            Long id,
            String code,
            String name,
            ActivationStatus status,
            String description
    ) {
        validateRequiredText(code, "Mã tiêu chí", 20);
        validateRequiredText(name, "Tên tiêu chí", 255);
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái tiêu chí không được để trống");
        }
        this.id = id;
        this.code = code;
        this.name = name;
        this.status = status;
        this.description = description;
    }

    private static void validateRequiredText(
            String value,
            String fieldName,
            int maxLength
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " không được để trống"
            );
        }

        int characterCount = value.codePointCount(0, value.length());

        if (characterCount > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " không được vượt quá "
                            + maxLength + " ký tự"
            );
        }
    }
}
