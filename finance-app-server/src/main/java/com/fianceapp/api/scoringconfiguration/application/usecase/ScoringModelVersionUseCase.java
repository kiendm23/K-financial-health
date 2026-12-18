package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringModelVersionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelVersionResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateScoringModelVersionRequest;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;

import java.util.List;

public interface ScoringModelVersionUseCase {
    ScoringModelVersionResponse publish(Long id);

    ScoringModelVersionResponse create(CreateScoringModelVersionRequest request);

    ScoringModelVersionResponse getById(Long id);

    List<ScoringModelVersionResponse> getVersions(ScoringModelVersionStatus status);

    ScoringModelVersionResponse update(UpdateScoringModelVersionRequest request);
}
