package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRule;

import java.util.List;
import java.util.Optional;

public interface ScoringRuleRepository {
    boolean existsByCodeAndVersion(String code, Integer version);

    ScoringRule save(ScoringRule rule);

    Optional<ScoringRule> findById(Long id);

    List<ScoringRule> findAll();
}
