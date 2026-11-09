package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

@Getter
public class CreateCriterionRequest {

    private final String code;
    private final String name;
    private final String description;

    public CreateCriterionRequest(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
}
