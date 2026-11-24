package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.CriterionResponse;
import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;

import java.util.List;

public interface CriterionUseCase {

    CriterionResponse create(CreateCriterionRequest request);

    List<CriterionResponse> getCriteria(ActivationStatus status);

}