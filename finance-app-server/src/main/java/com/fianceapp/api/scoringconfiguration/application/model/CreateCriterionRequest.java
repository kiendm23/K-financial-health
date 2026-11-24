package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import lombok.Getter;

@Getter
public class CreateCriterionRequest {

    private final String code;
    private final String name;
    private final ActivationStatus status;
    private final String description;

    public CreateCriterionRequest(String code, String name, ActivationStatus status, String description) {
        this.code = code;
        this.name = name;
        this.status = status;
        this.description = description;
    }
}
