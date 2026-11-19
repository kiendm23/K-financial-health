package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.scoringconfiguration.application.exception.FormulaCodeVersionAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.FormulaNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateFormulaRequest;
import com.fianceapp.api.scoringconfiguration.application.model.FormulaResponse;
import com.fianceapp.api.scoringconfiguration.application.repository.FormulaRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.FormulaUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.Formula;

import java.util.List;
import java.util.Objects;

public class FormulaService implements FormulaUseCase {
    private final FormulaRepository formulas;

    public FormulaService(FormulaRepository formulas) {
        this.formulas = Objects.requireNonNull(formulas, "FormulaRepository không được null");
    }

    @Override
    public FormulaResponse create(CreateFormulaRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu công thức không được null");
        }

        Formula formula = new Formula(
                request.getCode(),
                request.getVersion(),
                request.getExpression(),
                request.getImplementationKey(),
                request.getInputSchema(),
                request.getDescription());

        if (formulas.existsByCodeAndVersion(formula.getCode(), formula.getVersion())) {
            throw new FormulaCodeVersionAlreadyExistsException(
                    formula.getCode(),
                    formula.getVersion());
        }

        return FormulaResponse.from(formulas.save(formula));
    }

    @Override
    public FormulaResponse getById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID công thức phải lớn hơn 0");
        }
        return formulas.findById(id).map(FormulaResponse::from)
                .orElseThrow(() -> new FormulaNotFoundException(id));
    }

    @Override
    public List<FormulaResponse> getAll() {
        return formulas.findAll().stream().map(FormulaResponse::from).toList();
    }

    @Override
    public List<FormulaResponse> getByCode(String code) {
        if (code == null || code.isBlank() || code.codePointCount(0, code.length()) > 100) {
            throw new IllegalArgumentException("Mã công thức phải có từ 1 đến 100 ký tự và không được chỉ chứa khoảng trắng");
        }
        return formulas.findByCode(code).stream().map(FormulaResponse::from).toList();
    }
}
