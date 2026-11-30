package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.ModelIndicatorRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.Criterion;
import com.fianceapp.api.scoringconfiguration.domain.model.Formula;
import com.fianceapp.api.scoringconfiguration.domain.model.Indicator;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelCriterion;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelIndicator;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.CriterionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.FormulaJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.IndicatorJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ModelCriterionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ModelIndicatorJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataFormulaRepository;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataIndicatorRepository;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataModelCriterionRepository;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataModelIndicatorRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class ModelIndicatorPersistenceAdapter implements ModelIndicatorRepository {
    private final SpringDataModelIndicatorRepository configurations;
    private final SpringDataModelCriterionRepository criteria;
    private final SpringDataIndicatorRepository indicators;
    private final SpringDataFormulaRepository formulas;

    public ModelIndicatorPersistenceAdapter(SpringDataModelIndicatorRepository configurations,
                                            SpringDataModelCriterionRepository criteria,
                                            SpringDataIndicatorRepository indicators,
                                            SpringDataFormulaRepository formulas) {
        this.configurations = configurations;
        this.criteria = criteria;
        this.indicators = indicators;
        this.formulas = formulas;
    }

    @Override
    public boolean existsByModelCriterionIdAndIndicatorId(Long modelCriterionId, Long indicatorId) {
        return configurations.existsByModelCriterion_IdAndIndicator_Id(modelCriterionId, indicatorId);
    }

    @Override
    @Transactional
    public ModelIndicator save(ModelIndicator configuration) {
        ModelIndicatorJpaEntity entity = new ModelIndicatorJpaEntity(configuration.getId(),
                criteria.getReferenceById(configuration.getModelCriterionId()),
                indicators.getReferenceById(configuration.getIndicatorId()),
                formulas.getReferenceById(configuration.getFormulaId()),
                configuration.getScoringRuleId(), configuration.getFormulaParameters());
        return toDomain(configurations.saveAndFlush(entity));
    }

    @Override
    public List<ModelIndicator> findByModelCriterionId(Long modelCriterionId) {
        return configurations.findByModelCriterion_IdOrderByIdAsc(modelCriterionId).stream()
                .map(ModelIndicatorPersistenceAdapter::toDomain).toList();
    }

    @Override
    public Optional<ModelIndicator> findByIdAndModelCriterionId(Long id, Long modelCriterionId) {
        return configurations.findByIdAndModelCriterion_Id(id, modelCriterionId)
                .map(ModelIndicatorPersistenceAdapter::toDomain);
    }

    @Override
    public boolean hasResults(Long modelIndicatorId) {
        return configurations.countResultsByModelIndicatorId(modelIndicatorId) > 0;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        configurations.deleteById(id);
        configurations.flush();
    }

    private static ModelIndicator toDomain(ModelIndicatorJpaEntity entity) {
        ModelCriterionJpaEntity parent = entity.getModelCriterion();
        CriterionJpaEntity criterion = parent.getCriterion();
        Criterion domainCriterion = new Criterion(criterion.getId(), criterion.getCode(), criterion.getName(),
                criterion.getStatus(), criterion.getDescription());
        ModelCriterion domainParent = new ModelCriterion(parent.getId(), parent.getModelVersion().getId(),
                domainCriterion, parent.getScoringRuleId(), parent.getWeight());
        IndicatorJpaEntity indicator = entity.getIndicator();
        Indicator domainIndicator = new Indicator(indicator.getId(), indicator.getCriterion().getId(),
                indicator.getCode(), indicator.getName(), indicator.getUnit(), indicator.getValueType(),
                indicator.getMeasurementRole(), indicator.getDescription());
        FormulaJpaEntity formula = entity.getFormula();
        Formula domainFormula = new Formula(formula.getId(), formula.getCode(), formula.getVersion(),
                formula.getExpression(), formula.getImplementationKey(), formula.getInputSchema(), formula.getDescription());
        return new ModelIndicator(entity.getId(), domainParent, domainIndicator, domainFormula,
                entity.getScoringRuleId(), entity.getFormulaParameters());
    }
}
