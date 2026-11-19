package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.util.Map;

@Getter
public class CreateFormulaRequest {
    private final String code;
    private final Integer version;
    private final String expression;
    private final String implementationKey;
    private final Map<String, Object> inputSchema;
    private final String description;

    public CreateFormulaRequest(String code, Integer version, String expression, String implementationKey,
                                Map<String, Object> inputSchema, String description) {
        this.code = code;
        this.version = version;
        this.expression = expression;
        this.implementationKey = implementationKey;
        this.inputSchema = inputSchema;
        this.description = description;
    }
}
