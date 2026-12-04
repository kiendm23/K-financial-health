package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.ScoringRuleRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRule;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRulePoint;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ScoringRuleJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataScoringRuleRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class ScoringRulePersistenceAdapter implements ScoringRuleRepository {
    private final SpringDataScoringRuleRepository rules;

    public ScoringRulePersistenceAdapter(SpringDataScoringRuleRepository rules) {
        this.rules = rules;
    }

    @Override
    public boolean existsByCodeAndVersion(String code, Integer version) {
        return rules.existsByCodeAndVersion(code, version);
    }

    @Override
    @Transactional
    public ScoringRule save(ScoringRule rule) {
        if (rule.getId() != null) {
            throw new IllegalArgumentException("Module danh mục hiện chỉ tạo mới quy tắc; "
                    + "hãy tạo version mới để thay đổi cấu hình");
        }
        ScoringRuleJpaEntity entity = new ScoringRuleJpaEntity(rule.getCode(), rule.getVersion(), rule.getRuleType(),
                rule.getImplementationKey(), rule.getParameters(), rule.getDescription());
        rule.getPoints().forEach(point -> entity.addPoint(point.getInputValue(), point.getScoreValue()));
        return toDomain(rules.saveAndFlush(entity));
    }

    @Override
    public Optional<ScoringRule> findById(Long id) {
        return rules.findById(id).map(ScoringRulePersistenceAdapter::toDomain);
    }

    @Override
    public List<ScoringRule> findAll() {
        return rules.findAllByOrderByCodeAscVersionAscIdAsc().stream()
                .map(ScoringRulePersistenceAdapter::toDomain).toList();
    }

    private static ScoringRule toDomain(ScoringRuleJpaEntity entity) {
        List<ScoringRulePoint> points = entity.getPoints().stream()
                .map(point -> new ScoringRulePoint(point.getId(), point.getInputValue(), point.getScoreValue())).toList();
        return new ScoringRule(entity.getId(), entity.getCode(), entity.getVersion(), entity.getRuleType(),
                entity.getImplementationKey(), entity.getParameters(), entity.getDescription(), points);
    }
}
