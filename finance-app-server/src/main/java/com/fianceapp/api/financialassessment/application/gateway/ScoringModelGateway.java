package com.fianceapp.api.financialassessment.application.gateway;

import java.util.Optional;

public interface ScoringModelGateway {
    Optional<Long> findApplicableVersionId();
}
