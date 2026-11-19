package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.Formula;
import lombok.Getter;

import java.util.Map;

@Getter
public class FormulaResponse {
    private final Long id;
    private final String code;
    private final Integer version;
    private final String expression;
    private final String implementationKey;
    private final Map<String, Object> inputSchema;
    private final String description;

    private FormulaResponse(Formula formula) {
        this.id = formula.getId();
        this.code = formula.getCode();
        this.version = formula.getVersion();
        this.expression = formula.getExpression();
        this.implementationKey = formula.getImplementationKey();
        this.inputSchema = formula.getInputSchema();
        this.description = formula.getDescription();
    }

    public static FormulaResponse from(Formula formula) {
        return new FormulaResponse(formula);
    }
}
