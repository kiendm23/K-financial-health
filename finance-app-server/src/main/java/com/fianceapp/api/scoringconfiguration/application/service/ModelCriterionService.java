package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionInactiveException;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionHasIndicatorsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotEditableException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringRuleNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateModelCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ModelCriterionResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateModelCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ModelCriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelVersionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringRuleRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.ModelCriterionUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.Criterion;
import com.fianceapp.api.scoringconfiguration.domain.model.CriterionScoringRulePolicy;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelCriterion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class ModelCriterionService implements ModelCriterionUseCase {
    private final ModelCriterionRepository configurations;
    private final ScoringModelVersionRepository versions;
    private final CriterionRepository criteria;
    private final ScoringRuleRepository rules;
    private final TransactionRunner transactions;

    public ModelCriterionService(ModelCriterionRepository configurations, ScoringModelVersionRepository versions,
                                  CriterionRepository criteria, ScoringRuleRepository rules, TransactionRunner transactions) {
        this.configurations = Objects.requireNonNull(configurations, "ModelCriterionRepository không được null");
        this.versions = Objects.requireNonNull(versions, "ScoringModelVersionRepository không được null");
        this.criteria = Objects.requireNonNull(criteria, "CriterionRepository không được null");
        this.rules = Objects.requireNonNull(rules, "ScoringRuleRepository không được null");
        this.transactions = Objects.requireNonNull(transactions, "TransactionRunner không được null");
    }

    @Override
    public ModelCriterionResponse create(CreateModelCriterionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu cấu hình tiêu chí không được null");
        }
        requireValidId(request.getModelVersionId(), "ID phiên bản mô hình");
        requireValidId(request.getCriterionId(), "ID tiêu chí");
        if (request.getScoringRuleId() != null) {
            requireValidId(request.getScoringRuleId(), "ID quy tắc chấm điểm");
        }
        return transactions.required(() -> {
            requireEditableVersion(request.getModelVersionId());
            Criterion criterion = criteria.findById(request.getCriterionId())
                    .orElseThrow(() -> new CriterionNotFoundException(request.getCriterionId()));
            if (criterion.getStatus() != ActivationStatus.ACTIVE) {
                throw new CriterionInactiveException(criterion.getId());
            }
            requireCompatibleRule(criterion, request.getScoringRuleId());
            ModelCriterion configuration = new ModelCriterion(null, request.getModelVersionId(), criterion,
                    request.getScoringRuleId(), request.getWeight());
            if (configurations.existsByModelVersionIdAndCriterionId(request.getModelVersionId(), criterion.getId())) {
                throw new ModelCriterionAlreadyExistsException(request.getModelVersionId(), criterion.getId());
            }
            return ModelCriterionResponse.from(configurations.save(configuration));
        });
    }

    @Override
    public List<ModelCriterionResponse> getByModelVersionId(Long modelVersionId) {
        requireVersionExists(modelVersionId);
        return configurations.findByModelVersionId(modelVersionId).stream().map(ModelCriterionResponse::from).toList();
    }

    @Override
    public ModelCriterionResponse getById(Long modelVersionId, Long modelCriterionId) {
        requireValidId(modelCriterionId, "ID cấu hình tiêu chí");
        requireVersionExists(modelVersionId);
        return ModelCriterionResponse.from(requireConfiguration(modelVersionId, modelCriterionId));
    }

    @Override
    public ModelCriterionResponse update(UpdateModelCriterionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu sửa cấu hình tiêu chí không được null");
        }
        requireValidId(request.getModelVersionId(), "ID phiên bản mô hình");
        requireValidId(request.getModelCriterionId(), "ID cấu hình tiêu chí");
        if (!request.isWeightProvided() && !request.isScoringRuleIdProvided()) {
            throw new IllegalArgumentException("Phải gửi weight hoặc scoringRuleId để cập nhật cấu hình tiêu chí");
        }
        if (request.isScoringRuleIdProvided() && request.getScoringRuleId() != null) {
            requireValidId(request.getScoringRuleId(), "ID quy tắc chấm điểm");
        }
        return transactions.required(() -> {
            requireEditableVersion(request.getModelVersionId());
            ModelCriterion current = requireConfiguration(request.getModelVersionId(), request.getModelCriterionId());
            BigDecimal weight = request.isWeightProvided() ? request.getWeight() : current.getWeight();
            Long scoringRuleId = request.isScoringRuleIdProvided()
                    ? request.getScoringRuleId() : current.getScoringRuleId();
            requireCompatibleRule(current.getCriterion(), scoringRuleId);
            ModelCriterion updated = new ModelCriterion(current.getId(), current.getModelVersionId(),
                    current.getCriterion(), scoringRuleId, weight);
            return ModelCriterionResponse.from(configurations.save(updated));
        });
    }

    @Override
    public void delete(Long modelVersionId, Long modelCriterionId) {
        requireValidId(modelVersionId, "ID phiên bản mô hình");
        requireValidId(modelCriterionId, "ID cấu hình tiêu chí");
        transactions.required(() -> {
            requireEditableVersion(modelVersionId);
            ModelCriterion current = requireConfiguration(modelVersionId, modelCriterionId);
            if (configurations.hasIndicators(current.getId())) {
                throw new ModelCriterionHasIndicatorsException(current.getId());
            }
            configurations.deleteById(current.getId());
            return null;
        });
    }

    private void requireVersionExists(Long modelVersionId) {
        requireValidId(modelVersionId, "ID phiên bản mô hình");
        if (versions.findById(modelVersionId).isEmpty()) {
            throw new ScoringModelVersionNotFoundException(modelVersionId);
        }
    }

    private void requireEditableVersion(Long modelVersionId) {
        ScoringModelVersion version = versions.findByIdForUpdate(modelVersionId)
                .orElseThrow(() -> new ScoringModelVersionNotFoundException(modelVersionId));
        if (version.getStatus() != ScoringModelVersionStatus.DRAFT) {
            throw new ScoringModelVersionNotEditableException(modelVersionId);
        }
    }

    private ModelCriterion requireConfiguration(Long modelVersionId, Long modelCriterionId) {
        return configurations.findByIdAndModelVersionId(modelCriterionId, modelVersionId)
                .orElseThrow(() -> new ModelCriterionNotFoundException(modelVersionId, modelCriterionId));
    }

    private void requireCompatibleRule(Criterion criterion, Long scoringRuleId) {
        if (scoringRuleId == null) {
            return;
        }
        requireValidId(scoringRuleId, "ID quy tắc chấm điểm");
        ScoringRule rule = rules.findById(scoringRuleId)
                .orElseThrow(() -> new ScoringRuleNotFoundException(scoringRuleId));
        CriterionScoringRulePolicy.requireCompatible(criterion, rule);
    }

    private static void requireValidId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0");
        }
    }
}
