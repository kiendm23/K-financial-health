package com.fianceapp.api.assessmentscoring.infrastructure.persistence.adapter;

import com.fianceapp.api.assessmentscoring.application.model.AssessmentScoringResult.CriterionResult;
import com.fianceapp.api.assessmentscoring.application.model.AssessmentScoringResult.IndicatorResult;
import com.fianceapp.api.assessmentscoring.application.repository.AssessmentScoreRepository;
import com.fianceapp.api.assessmentscoring.domain.model.AssessmentScore;
import com.fianceapp.api.assessmentscoring.infrastructure.persistence.entity.CriterionResultJpaEntity;
import com.fianceapp.api.assessmentscoring.infrastructure.persistence.entity.IndicatorResultJpaEntity;
import com.fianceapp.api.assessmentscoring.infrastructure.persistence.repository.SpringDataCriterionResultRepository;
import com.fianceapp.api.assessmentscoring.infrastructure.persistence.repository.SpringDataIndicatorResultRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Repository
public class AssessmentScorePersistenceAdapter implements AssessmentScoreRepository {
    private final SpringDataCriterionResultRepository criteria;
    private final SpringDataIndicatorResultRepository indicators;

    public AssessmentScorePersistenceAdapter(SpringDataCriterionResultRepository criteria,
                                             SpringDataIndicatorResultRepository indicators) {
        this.criteria = criteria;
        this.indicators = indicators;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void save(AssessmentScore score, LocalDateTime calculatedAt) {
        for (var criterion : score.criteria()) {
            var criterionRow = criteria.save(new CriterionResultJpaEntity(score.assessmentId(), criterion, calculatedAt));
            var indicatorRows = criterion.indicators().stream()
                    .map(indicator -> new IndicatorResultJpaEntity(criterionRow.getId(), indicator))
                    .toList();
            indicators.saveAll(indicatorRows);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CriterionResult> findByAssessmentId(long assessmentId) {
        var rows = criteria.findResults(assessmentId);
        if (rows.isEmpty()) {
            return List.of();
        }

        var criterionResultIds = rows.stream().map(SpringDataCriterionResultRepository.ResultRow::getId).toList();
        var indicatorsByCriterion = new HashMap<Long, List<IndicatorResult>>();
        for (var row : indicators.findResults(criterionResultIds)) {
            var result = new IndicatorResult(row.getModelIndicatorId(), row.getCode(), row.getName(), row.getUnit(),
                    row.getNumericValue(), row.getNormalizedScore());
            indicatorsByCriterion.computeIfAbsent(row.getCriterionResultId(), ignored -> new ArrayList<>()).add(result);
        }

        return rows.stream()
                .map(row -> new CriterionResult(row.getModelCriterionId(), row.getCode(), row.getName(),
                        row.getScore(), row.getWeightUsed(), row.getWeightedScore(),
                        indicatorsByCriterion.getOrDefault(row.getId(), List.of())))
                .toList();
    }
}
