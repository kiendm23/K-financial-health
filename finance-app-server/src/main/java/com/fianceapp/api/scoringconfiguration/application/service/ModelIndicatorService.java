package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionInactiveException;
import com.fianceapp.api.scoringconfiguration.application.exception.FormulaNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.IndicatorNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelIndicatorAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelIndicatorHasResultsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelIndicatorNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotEditableException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringRuleNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateModelIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ModelIndicatorResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateModelIndicatorRequest;
import com.fianceapp.api.scoringconfiguration.application.repository.FormulaRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.IndicatorRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ModelCriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ModelIndicatorRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelVersionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringRuleRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.ModelIndicatorUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.Formula;
import com.fianceapp.api.scoringconfiguration.domain.model.FormulaImplementationKey;
import com.fianceapp.api.scoringconfiguration.domain.model.Indicator;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelCriterion;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelIndicator;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRule;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRuleImplementationKey;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ModelIndicatorService implements ModelIndicatorUseCase {
    private final ModelIndicatorRepository configurations;
    private final ModelCriterionRepository criteria;
    private final ScoringModelVersionRepository versions;
    private final IndicatorRepository indicators;
    private final FormulaRepository formulas;
    private final ScoringRuleRepository rules;
    private final TransactionRunner transactions;

    public ModelIndicatorService(ModelIndicatorRepository configurations, ModelCriterionRepository criteria,
                                  ScoringModelVersionRepository versions, IndicatorRepository indicators,
                                  FormulaRepository formulas, ScoringRuleRepository rules,
                                  TransactionRunner transactions) {
        this.configurations = Objects.requireNonNull(configurations, "ModelIndicatorRepository không được null");
        this.criteria = Objects.requireNonNull(criteria, "ModelCriterionRepository không được null");
        this.versions = Objects.requireNonNull(versions, "ScoringModelVersionRepository không được null");
        this.indicators = Objects.requireNonNull(indicators, "IndicatorRepository không được null");
        this.formulas = Objects.requireNonNull(formulas, "FormulaRepository không được null");
        this.rules = Objects.requireNonNull(rules, "ScoringRuleRepository không được null");
        this.transactions = Objects.requireNonNull(transactions, "TransactionRunner không được null");
    }

    @Override
    public ModelIndicatorResponse create(CreateModelIndicatorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu cấu hình đặc trưng không được null");
        }
        requireValidScope(request.getModelVersionId(), request.getModelCriterionId());
        requireValidId(request.getIndicatorId(), "ID đặc trưng");
        requireValidId(request.getFormulaId(), "ID công thức");
        if (request.getScoringRuleId() != null) {
            requireValidId(request.getScoringRuleId(), "ID quy tắc chấm điểm");
        }
        return transactions.required(() -> {
            requireEditableVersion(request.getModelVersionId());

            ModelCriterion parent = requireModelCriterion(
                    request.getModelVersionId(),
                    request.getModelCriterionId());

            if (parent.getCriterion().getStatus() != ActivationStatus.ACTIVE) {
                throw new CriterionInactiveException(parent.getCriterionId());
            }
            Indicator indicator = indicators.findByIdAndCriterionId(request.getIndicatorId(), parent.getCriterionId())
                    .orElseThrow(() -> new IndicatorNotFoundException(parent.getCriterionId(), request.getIndicatorId()));

            Formula formula = requireFormula(request.getFormulaId());
            requireCompatibleConfiguration(indicator, formula, request.getFormulaParameters());
            requireCompatibleRule(indicator, request.getScoringRuleId());
            ModelIndicator configuration = new ModelIndicator(null, parent, indicator, formula,
                    request.getScoringRuleId(), request.getFormulaParameters());
            if (configurations.existsByModelCriterionIdAndIndicatorId(parent.getId(), indicator.getId())) {
                throw new ModelIndicatorAlreadyExistsException(parent.getId(), indicator.getId());
            }
            return ModelIndicatorResponse.from(configurations.save(configuration));
        });
    }

    @Override
    public List<ModelIndicatorResponse> getByModelCriterionId(Long modelVersionId, Long modelCriterionId) {
        requireReadableParent(modelVersionId, modelCriterionId);
        return configurations.findByModelCriterionId(modelCriterionId).stream().map(ModelIndicatorResponse::from).toList();
    }

    @Override
    public ModelIndicatorResponse getById(Long modelVersionId, Long modelCriterionId, Long modelIndicatorId) {
        requireValidId(modelIndicatorId, "ID cấu hình đặc trưng");
        requireReadableParent(modelVersionId, modelCriterionId);
        return ModelIndicatorResponse.from(requireConfiguration(modelCriterionId, modelIndicatorId));
    }

    @Override
    public ModelIndicatorResponse update(UpdateModelIndicatorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu sửa cấu hình đặc trưng không được null");
        }
        requireValidScope(request.getModelVersionId(), request.getModelCriterionId());
        requireValidId(request.getModelIndicatorId(), "ID cấu hình đặc trưng");
        if (!request.isFormulaIdProvided() && !request.isFormulaParametersProvided() && !request.isScoringRuleIdProvided()) {
            throw new IllegalArgumentException("Phải gửi formulaId, scoringRuleId hoặc formulaParameters để cập nhật");
        }
        if (request.isFormulaIdProvided()) {
            requireValidId(request.getFormulaId(), "ID công thức");
        }
        if (request.isScoringRuleIdProvided() && request.getScoringRuleId() != null) {
            requireValidId(request.getScoringRuleId(), "ID quy tắc chấm điểm");
        }
        return transactions.required(() -> {
            requireEditableVersion(request.getModelVersionId());
            ModelCriterion parent = requireModelCriterion(request.getModelVersionId(), request.getModelCriterionId());
            ModelIndicator current = requireConfiguration(parent.getId(), request.getModelIndicatorId());
            Formula formula = request.isFormulaIdProvided() ? requireFormula(request.getFormulaId()) : current.getFormula();
            Map<String, Object> parameters = request.isFormulaParametersProvided()
                    ? request.getFormulaParameters() : current.getFormulaParameters();
            Long scoringRuleId = request.isScoringRuleIdProvided()
                    ? request.getScoringRuleId() : current.getScoringRuleId();
            requireCompatibleConfiguration(current.getIndicator(), formula, parameters);
            requireCompatibleRule(current.getIndicator(), scoringRuleId);
            ModelIndicator updated = new ModelIndicator(current.getId(), parent, current.getIndicator(), formula,
                    scoringRuleId, parameters);
            return ModelIndicatorResponse.from(configurations.save(updated));
        });
    }

    @Override
    public void delete(Long modelVersionId, Long modelCriterionId, Long modelIndicatorId) {
        requireValidScope(modelVersionId, modelCriterionId);
        requireValidId(modelIndicatorId, "ID cấu hình đặc trưng");
        transactions.required(() -> {
            requireEditableVersion(modelVersionId);
            requireModelCriterion(modelVersionId, modelCriterionId);
            ModelIndicator current = requireConfiguration(modelCriterionId, modelIndicatorId);
            if (configurations.hasResults(current.getId())) {
                throw new ModelIndicatorHasResultsException(current.getId());
            }
            configurations.deleteById(current.getId());
            return null;
        });
    }

    private void requireReadableParent(Long modelVersionId, Long modelCriterionId) {
        requireValidScope(modelVersionId, modelCriterionId);
        if (versions.findById(modelVersionId).isEmpty()) {
            throw new ScoringModelVersionNotFoundException(modelVersionId);
        }
        requireModelCriterion(modelVersionId, modelCriterionId);
    }

    private void requireEditableVersion(Long modelVersionId) {
        ScoringModelVersion version = versions.findByIdForUpdate(modelVersionId)
                .orElseThrow(() -> new ScoringModelVersionNotFoundException(modelVersionId));
        if (version.getStatus() != ScoringModelVersionStatus.DRAFT) {
            throw new ScoringModelVersionNotEditableException(modelVersionId);
        }
    }

    private ModelCriterion requireModelCriterion(Long modelVersionId, Long modelCriterionId) {
        return criteria.findByIdAndModelVersionId(modelCriterionId, modelVersionId)
                .orElseThrow(() -> new ModelCriterionNotFoundException(modelVersionId, modelCriterionId));
    }

    private ModelIndicator requireConfiguration(Long modelCriterionId, Long modelIndicatorId) {
        return configurations.findByIdAndModelCriterionId(modelIndicatorId, modelCriterionId)
                .orElseThrow(() -> new ModelIndicatorNotFoundException(modelCriterionId, modelIndicatorId));
    }

    private Formula requireFormula(Long formulaId) {
        return formulas.findById(formulaId).orElseThrow(() -> new FormulaNotFoundException(formulaId));
    }

    private void requireCompatibleRule(Indicator indicator, Long scoringRuleId) {
        if (scoringRuleId == null) {
            return;
        }
        requireValidId(scoringRuleId, "ID quy tắc chấm điểm");
        ScoringRule rule = rules.findById(scoringRuleId)
                .orElseThrow(() -> new ScoringRuleNotFoundException(scoringRuleId));
        ScoringRuleImplementationKey.requireCompatible(indicator, rule);
    }

    private static void requireCompatibleConfiguration(Indicator indicator, Formula formula,
                                                        Map<String, Object> parameters) {
        FormulaImplementationKey.requireCompatible(indicator, formula.getImplementationKey());
        if (parameters != null && !parameters.isEmpty()) {
            throw new IllegalArgumentException("Các bộ xử lý công thức hiện tại không có tham số cấu hình riêng; "
                    + "formulaParameters chỉ nhận null hoặc {}. Không nhập số liệu thu/chi vào cấu hình");
        }
    }

    private static void requireValidScope(Long modelVersionId, Long modelCriterionId) {
        requireValidId(modelVersionId, "ID phiên bản mô hình");
        requireValidId(modelCriterionId, "ID cấu hình tiêu chí");
    }

    private static void requireValidId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0");
        }
    }
}
