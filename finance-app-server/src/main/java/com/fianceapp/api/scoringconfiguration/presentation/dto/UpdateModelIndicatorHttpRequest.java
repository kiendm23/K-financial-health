package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Getter;

import java.util.Map;

@Getter
public class UpdateModelIndicatorHttpRequest {
    private Long formulaId;
    private Map<String, Object> formulaParameters;

    @JsonIgnore
    private boolean formulaIdProvided;

    @JsonIgnore
    private boolean formulaParametersProvided;

    @JsonSetter("formulaId")
    public void setFormulaId(Long formulaId) {
        this.formulaId = formulaId;
        this.formulaIdProvided = true;
    }

    @JsonSetter("formulaParameters")
    public void setFormulaParameters(Map<String, Object> formulaParameters) {
        this.formulaParameters = formulaParameters;
        this.formulaParametersProvided = true;
    }
}
