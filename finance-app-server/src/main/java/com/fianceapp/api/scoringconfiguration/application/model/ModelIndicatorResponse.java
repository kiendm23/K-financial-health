package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.IndicatorValueType;
import com.fianceapp.api.scoringconfiguration.domain.model.MeasurementRole;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelIndicator;
import lombok.Getter;

import java.util.Map;

@Getter
public class ModelIndicatorResponse {
    private final Long id;
    private final Long modelVersionId;
    private final Long modelCriterionId;
    private final Long criterionId;
    private final Long indicatorId;
    private final String indicatorCode;
    private final String indicatorName;
    private final String unit;
    private final IndicatorValueType valueType;
    private final MeasurementRole measurementRole;
    private final Long formulaId;
    private final String formulaCode;
    private final Integer formulaVersion;
    private final String formulaImplementationKey;
    private final String formulaExpression;
    private final Long scoringRuleId;
    private final Map<String, Object> formulaParameters;

    private ModelIndicatorResponse(ModelIndicator configuration) {
        this.id = configuration.getId();
        this.modelVersionId = configuration.getModelVersionId();
        this.modelCriterionId = configuration.getModelCriterionId();
        this.criterionId = configuration.getModelCriterion().getCriterionId();
        this.indicatorId = configuration.getIndicatorId();
        this.indicatorCode = configuration.getIndicator().getCode();
        this.indicatorName = configuration.getIndicator().getName();
        this.unit = configuration.getIndicator().getUnit();
        this.valueType = configuration.getIndicator().getValueType();
        this.measurementRole = configuration.getIndicator().getMeasurementRole();
        this.formulaId = configuration.getFormulaId();
        this.formulaCode = configuration.getFormula().getCode();
        this.formulaVersion = configuration.getFormula().getVersion();
        this.formulaImplementationKey = configuration.getFormula().getImplementationKey();
        this.formulaExpression = configuration.getFormula().getExpression();
        this.scoringRuleId = configuration.getScoringRuleId();
        this.formulaParameters = configuration.getFormulaParameters();
    }

    public static ModelIndicatorResponse from(ModelIndicator configuration) {
        return new ModelIndicatorResponse(configuration);
    }
}
