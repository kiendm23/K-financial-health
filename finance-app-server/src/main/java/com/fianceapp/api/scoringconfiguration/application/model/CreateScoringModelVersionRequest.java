package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

@Getter
public class CreateScoringModelVersionRequest {
    private final String versionCode;
    private final String name;
    private final String description;

    public CreateScoringModelVersionRequest(String versionCode, String name, String description) {
        this.versionCode = versionCode;
        this.name = name;
        this.description = description;
    }
}
