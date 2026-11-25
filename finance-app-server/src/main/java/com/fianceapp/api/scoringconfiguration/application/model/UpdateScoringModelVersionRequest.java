package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

@Getter
public class UpdateScoringModelVersionRequest {
    private final Long id;
    private final String versionCode;
    private final String name;
    private final String description;

    public UpdateScoringModelVersionRequest(Long id, String versionCode, String name, String description) {
        this.id = id;
        this.versionCode = versionCode;
        this.name = name;
        this.description = description;
    }
}
