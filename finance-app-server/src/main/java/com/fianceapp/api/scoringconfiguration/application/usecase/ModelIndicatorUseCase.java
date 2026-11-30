package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateModelIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ModelIndicatorResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateModelIndicatorRequest;

import java.util.List;

public interface ModelIndicatorUseCase {
    ModelIndicatorResponse create(CreateModelIndicatorRequest request);

    List<ModelIndicatorResponse> getByModelCriterionId(Long modelVersionId, Long modelCriterionId);

    ModelIndicatorResponse getById(Long modelVersionId, Long modelCriterionId, Long modelIndicatorId);

    ModelIndicatorResponse update(UpdateModelIndicatorRequest request);

    void delete(Long modelVersionId, Long modelCriterionId, Long modelIndicatorId);
}
