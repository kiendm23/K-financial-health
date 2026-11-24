package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import lombok.Getter;

@Getter
public class CriterionResponse {

    private final Long id;
    private final String code;
    private final String name;
    private final ActivationStatus status;
    private final String description;

    public CriterionResponse(Long id, String code, String name, ActivationStatus status, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.status = status;
        this.description = description;
    }
}
