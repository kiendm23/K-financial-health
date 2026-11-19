package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateFormulaRequest;
import com.fianceapp.api.scoringconfiguration.application.model.FormulaResponse;

import java.util.List;

public interface FormulaUseCase {
    FormulaResponse create(CreateFormulaRequest request);

    FormulaResponse getById(Long id);

    List<FormulaResponse> getAll();

    List<FormulaResponse> getByCode(String code);
}
