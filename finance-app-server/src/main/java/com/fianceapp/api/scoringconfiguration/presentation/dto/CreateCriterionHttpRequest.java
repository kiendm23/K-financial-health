package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCriterionHttpRequest {
    private String code;
    private String name;
    private ActivationStatus status;
    private String description;
}
