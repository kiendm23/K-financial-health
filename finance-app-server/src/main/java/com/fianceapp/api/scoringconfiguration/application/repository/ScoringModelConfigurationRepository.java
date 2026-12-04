package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration;

import java.util.Optional;

public interface ScoringModelConfigurationRepository {
    Optional<ScoringModelConfiguration> findByVersionId(Long modelVersionId);
}
