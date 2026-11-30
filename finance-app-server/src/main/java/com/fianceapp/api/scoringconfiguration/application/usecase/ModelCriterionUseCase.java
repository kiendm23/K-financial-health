package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateModelCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ModelCriterionResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateModelCriterionRequest;

import java.util.List;

public interface ModelCriterionUseCase {
    ModelCriterionResponse create(CreateModelCriterionRequest request);

    List<ModelCriterionResponse> getByModelVersionId(Long modelVersionId);

    ModelCriterionResponse getById(Long modelVersionId, Long modelCriterionId);

    ModelCriterionResponse update(UpdateModelCriterionRequest request);

    void delete(Long modelVersionId, Long modelCriterionId);
}
