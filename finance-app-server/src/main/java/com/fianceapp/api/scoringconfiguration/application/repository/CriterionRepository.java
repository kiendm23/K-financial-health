package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.Criterion;

import java.util.List;

public interface CriterionRepository {

    boolean existByCode(String code);

    boolean existsById(Long id);

    Criterion save(Criterion criterion);

    List<Criterion> findAll();

    List<Criterion> findByStatus(ActivationStatus status);
}
