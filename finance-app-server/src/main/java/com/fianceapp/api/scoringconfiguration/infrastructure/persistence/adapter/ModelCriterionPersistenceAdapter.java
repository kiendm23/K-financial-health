package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.ModelCriterionRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.Criterion;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelCriterion;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.CriterionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ModelCriterionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataCriterionRepository;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataModelCriterionRepository;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataScoringModelVersionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class ModelCriterionPersistenceAdapter implements ModelCriterionRepository {
    private final SpringDataModelCriterionRepository configurations;
    private final SpringDataScoringModelVersionRepository versions;
    private final SpringDataCriterionRepository criteria;

    public ModelCriterionPersistenceAdapter(SpringDataModelCriterionRepository configurations,
                                            SpringDataScoringModelVersionRepository versions,
                                            SpringDataCriterionRepository criteria) {
        this.configurations = configurations;
        this.versions = versions;
        this.criteria = criteria;
    }

    @Override
    public boolean existsByModelVersionIdAndCriterionId(Long modelVersionId, Long criterionId) {
        return configurations.existsByModelVersion_IdAndCriterion_Id(modelVersionId, criterionId);
    }

    @Override
    @Transactional
    public ModelCriterion save(ModelCriterion configuration) {
        ModelCriterionJpaEntity entity = new ModelCriterionJpaEntity(configuration.getId(),
                versions.getReferenceById(configuration.getModelVersionId()),
                criteria.getReferenceById(configuration.getCriterionId()),
                configuration.getScoringRuleId(), configuration.getWeight());
        return toDomain(configurations.saveAndFlush(entity));
    }

    @Override
    public List<ModelCriterion> findByModelVersionId(Long modelVersionId) {
        return configurations.findByModelVersion_IdOrderByIdAsc(modelVersionId).stream()
                .map(ModelCriterionPersistenceAdapter::toDomain).toList();
    }

    @Override
    public Optional<ModelCriterion> findByIdAndModelVersionId(Long id, Long modelVersionId) {
        return configurations.findByIdAndModelVersion_Id(id, modelVersionId)
                .map(ModelCriterionPersistenceAdapter::toDomain);
    }

    @Override
    public boolean hasIndicators(Long modelCriterionId) {
        return configurations.countIndicatorsByModelCriterionId(modelCriterionId) > 0;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        configurations.deleteById(id);
        configurations.flush();
    }

    private static ModelCriterion toDomain(ModelCriterionJpaEntity entity) {
        CriterionJpaEntity criterion = entity.getCriterion();
        Criterion domainCriterion = new Criterion(criterion.getId(), criterion.getCode(), criterion.getName(),
                criterion.getStatus(), criterion.getDescription());
        return new ModelCriterion(entity.getId(), entity.getModelVersion().getId(), domainCriterion,
                entity.getScoringRuleId(), entity.getWeight());
    }
}
