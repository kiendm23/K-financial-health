package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.model.IndicatorResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateIndicatorRequest;

import java.util.List;

public interface IndicatorUseCase {
    IndicatorResponse create(CreateIndicatorRequest request);

    IndicatorResponse update(UpdateIndicatorRequest request);

    List<IndicatorResponse> getAll();

    List<IndicatorResponse> getByCriterionId(Long criterionId);
}
