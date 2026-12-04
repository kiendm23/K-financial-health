package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringRuleCodeVersionAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringRuleNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringRuleRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringRuleResponse;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringRuleRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.ScoringRuleUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRule;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRulePoint;

import java.util.List;
import java.util.Objects;

public class ScoringRuleService implements ScoringRuleUseCase {
    private final ScoringRuleRepository rules;
    private final TransactionRunner transactions;

    public ScoringRuleService(ScoringRuleRepository rules, TransactionRunner transactions) {
        this.rules = Objects.requireNonNull(rules, "ScoringRuleRepository không được null");
        this.transactions = Objects.requireNonNull(transactions, "TransactionRunner không được null");
    }

    @Override
    public ScoringRuleResponse create(CreateScoringRuleRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu quy tắc không được null");
        }
        List<ScoringRulePoint> points = request.getPoints() == null ? null : request.getPoints().stream()
                .map(point -> {
                    if (point == null) {
                        throw new IllegalArgumentException("Danh sách điểm neo không được chứa phần tử null");
                    }
                    return new ScoringRulePoint(point.getInputValue(), point.getScoreValue());
                }).toList();
        ScoringRule rule = new ScoringRule(request.getCode(), request.getVersion(), request.getRuleType(),
                request.getImplementationKey(), request.getParameters(), request.getDescription(), points);
        return transactions.required(() -> {
            if (rules.existsByCodeAndVersion(rule.getCode(), rule.getVersion())) {
                throw new ScoringRuleCodeVersionAlreadyExistsException(rule.getCode(), rule.getVersion());
            }
            return ScoringRuleResponse.from(rules.save(rule));
        });
    }

    @Override
    public List<ScoringRuleResponse> getAll() {
        return rules.findAll().stream().map(ScoringRuleResponse::from).toList();
    }

    @Override
    public ScoringRuleResponse getById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID quy tắc phải lớn hơn 0");
        }
        return rules.findById(id).map(ScoringRuleResponse::from)
                .orElseThrow(() -> new ScoringRuleNotFoundException(id));
    }
}
