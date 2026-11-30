package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ModelIndicator;

import java.util.List;
import java.util.Optional;

public interface ModelIndicatorRepository {
    boolean existsByModelCriterionIdAndIndicatorId(Long modelCriterionId, Long indicatorId);

    ModelIndicator save(ModelIndicator configuration);

    List<ModelIndicator> findByModelCriterionId(Long modelCriterionId);

    Optional<ModelIndicator> findByIdAndModelCriterionId(Long id, Long modelCriterionId);

    boolean hasResults(Long modelIndicatorId);

    void deleteById(Long id);
}
