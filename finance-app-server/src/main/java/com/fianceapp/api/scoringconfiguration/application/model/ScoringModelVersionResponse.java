package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ScoringModelVersionResponse {
    private final Long id;
    private final String versionCode;
    private final String name;
    private final ScoringModelVersionStatus status;
    private final String description;
    private final LocalDateTime createdAt;
    private final LocalDateTime publishedAt;

    private ScoringModelVersionResponse(ScoringModelVersion version) {
        this.id = version.getId();
        this.versionCode = version.getVersionCode();
        this.name = version.getName();
        this.status = version.getStatus();
        this.description = version.getDescription();
        this.createdAt = version.getCreatedAt();
        this.publishedAt = version.getPublishedAt();
    }

    public static ScoringModelVersionResponse from(ScoringModelVersion version) {
        return new ScoringModelVersionResponse(version);
    }
}
