package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelConfigurationResponse;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelVersionValidationResponse;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelConfigurationRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.ValidateScoringModelVersionUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfigurationValidator;

import java.util.Objects;

public class ValidateScoringModelVersionService implements ValidateScoringModelVersionUseCase {
    private final ScoringModelConfigurationRepository configurations;

    public ValidateScoringModelVersionService(ScoringModelConfigurationRepository configurations) {
        this.configurations = Objects.requireNonNull(configurations);
    }

    @Override
    public ScoringModelVersionValidationResponse validate(Long modelVersionId) {
        if (modelVersionId == null || modelVersionId <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }
        var configuration = configurations.findByVersionId(modelVersionId)
                .orElseThrow(() -> new ScoringModelVersionNotFoundException(modelVersionId));
        var result = ScoringModelConfigurationValidator.validate(configuration);
        return new ScoringModelVersionValidationResponse(modelVersionId, result.valid(), result.totalWeight(),
                result.valid() ? ScoringModelConfigurationResponse.from(configuration) : null, result.errors());
    }
}
