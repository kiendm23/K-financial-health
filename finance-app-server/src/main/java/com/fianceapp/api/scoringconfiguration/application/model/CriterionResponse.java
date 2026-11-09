package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

@Getter
public class CriterionResponse {

    private final Long id;
    private final String code;
    private final String name;
    private final String description;

    public CriterionResponse(Long id, String code, String name, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
    }
}
