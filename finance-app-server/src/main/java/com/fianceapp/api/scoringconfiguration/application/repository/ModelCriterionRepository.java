package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ModelCriterion;

import java.util.List;
import java.util.Optional;

public interface ModelCriterionRepository {
    boolean existsByModelVersionIdAndCriterionId(Long modelVersionId, Long criterionId);

    ModelCriterion save(ModelCriterion configuration);

    List<ModelCriterion> findByModelVersionId(Long modelVersionId);

    Optional<ModelCriterion> findByIdAndModelVersionId(Long id, Long modelVersionId);

    boolean hasIndicators(Long modelCriterionId);

    void deleteById(Long id);
}
