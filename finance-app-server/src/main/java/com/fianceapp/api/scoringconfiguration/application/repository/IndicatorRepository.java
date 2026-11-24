package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.Indicator;

import java.util.List;

public interface IndicatorRepository {

    boolean existsByCriterionIdAndCode(Long criterionId, String code);

    Indicator save(Indicator indicator);

    List<Indicator> findAll();

    List<Indicator> findByCriterionId(Long criterionId);

}
