package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.IndicatorCodeAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.IndicatorNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.model.IndicatorResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.IndicatorRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.IndicatorUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.Indicator;

import java.util.List;
import java.util.Objects;

public class IndicatorService implements IndicatorUseCase {
    private final IndicatorRepository indicatorRepository;
    private final CriterionRepository criterionRepository;
    private final TransactionRunner transactions;

    public IndicatorService(IndicatorRepository indicatorRepository, CriterionRepository criterionRepository,
                            TransactionRunner transactions) {
        this.indicatorRepository = Objects.requireNonNull(indicatorRepository, "IndicatorRepository không được null");
        this.criterionRepository = Objects.requireNonNull(criterionRepository, "CriterionRepository không được null");
        this.transactions = Objects.requireNonNull(transactions, "TransactionRunner không được null");
    }

    @Override
    public IndicatorResponse create(CreateIndicatorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu đặc trưng không được null");
        }
        if (request.getValueType() == null) {
            throw new IllegalArgumentException("Kiểu giá trị không được để trống");
        }
        if (request.getMeasurementRole() == null) {
            throw new IllegalArgumentException("Vai trò đo lường không được để trống");
        }

        Indicator indicator = new Indicator(
                request.getCriterionId(),
                request.getCode(),
                request.getName(),
                request.getUnit(),
                request.getValueType(),
                request.getMeasurementRole(),
                request.getDescription()
        );

        requireCriterionExists(indicator.getCriterionId());

        if (indicatorRepository.existsByCriterionIdAndCode(indicator.getCriterionId(), indicator.getCode())) {
            throw new IndicatorCodeAlreadyExistsException(indicator.getCriterionId(), indicator.getCode());
        }

        Indicator savedIndicator = indicatorRepository.save(indicator);
        return toResponse(savedIndicator);
    }

    @Override
    public IndicatorResponse update(UpdateIndicatorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu sửa đặc trưng không được null");
        }
        if (request.getIndicatorId() == null || request.getIndicatorId() <= 0) {
            throw new IllegalArgumentException("ID đặc trưng phải lớn hơn 0");
        }
        return transactions.required(() -> updateIndicator(request));
    }

    private IndicatorResponse updateIndicator(UpdateIndicatorRequest request) {
        Long criterionId = request.getCriterionId();
        Long indicatorId = request.getIndicatorId();
        requireCriterionExists(criterionId);

        Indicator current = indicatorRepository.findByIdAndCriterionId(indicatorId, criterionId)
                .orElseThrow(() -> new IndicatorNotFoundException(criterionId, indicatorId));

        Indicator updated = new Indicator(
                current.getId(),
                current.getCriterionId(),
                request.getCode() != null ? request.getCode() : current.getCode(),
                request.getName() != null ? request.getName() : current.getName(),
                request.getUnit() != null ? request.getUnit() : current.getUnit(),
                request.getValueType() != null ? request.getValueType() : current.getValueType(),
                request.getMeasurementRole() != null ? request.getMeasurementRole() : current.getMeasurementRole(),
                request.getDescription() != null ? request.getDescription() : current.getDescription()
        );

        if (indicatorRepository.existsByCriterionIdAndCodeAndIdNot(criterionId, updated.getCode(), indicatorId)) {
            throw new IndicatorCodeAlreadyExistsException(criterionId, updated.getCode());
        }

        return toResponse(indicatorRepository.save(updated));
    }

    @Override
    public List<IndicatorResponse> getAll() {
        return indicatorRepository.findAll().stream()
                .map(IndicatorService::toResponse)
                .toList();
    }

    @Override
    public List<IndicatorResponse> getByCriterionId(Long criterionId) {
        requireCriterionExists(criterionId);
        return indicatorRepository.findByCriterionId(criterionId).stream()
                .map(IndicatorService::toResponse)
                .toList();
    }

    private void requireCriterionExists(Long criterionId) {
        if (criterionId == null || criterionId <= 0) {
            throw new IllegalArgumentException("ID tiêu chí phải lớn hơn 0");
        }
        if (!criterionRepository.existsById(criterionId)) {
            throw new CriterionNotFoundException(criterionId);
        }
    }

    private static IndicatorResponse toResponse(Indicator indicator) {
        return new IndicatorResponse(
                indicator.getId(),
                indicator.getCriterionId(),
                indicator.getCode(),
                indicator.getName(),
                indicator.getUnit(),
                indicator.getValueType(),
                indicator.getMeasurementRole(),
                indicator.getDescription()
        );
    }
}
