package com.fianceapp.api.scoringconfiguration.presentation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCriterionHttpRequest {
    private String code;
    private String name;
    private String description;
}
