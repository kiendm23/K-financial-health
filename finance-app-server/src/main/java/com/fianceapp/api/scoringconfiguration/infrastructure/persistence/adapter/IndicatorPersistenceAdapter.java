package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.IndicatorRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.Indicator;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.CriterionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.IndicatorJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataCriterionRepository;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataIndicatorRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class IndicatorPersistenceAdapter implements IndicatorRepository {
    private final SpringDataIndicatorRepository indicators;
    private final SpringDataCriterionRepository criteria;

    public IndicatorPersistenceAdapter(SpringDataIndicatorRepository indicators, SpringDataCriterionRepository criteria) {
        this.indicators = indicators;
        this.criteria = criteria;
    }

    @Override
    public boolean existsByCriterionIdAndCode(Long criterionId, String code) {
        return indicators.existsByCriterion_IdAndCode(criterionId, code);
    }

    @Override
    @Transactional
    public Indicator save(Indicator indicator) {
        CriterionJpaEntity criterion = criteria.getReferenceById(indicator.getCriterionId());
        IndicatorJpaEntity entity = new IndicatorJpaEntity(indicator.getId(), criterion, indicator.getCode(),
                indicator.getName(), indicator.getUnit(), indicator.getValueType(), indicator.getMeasurementRole(),
                indicator.getDescription());
        return toDomain(indicators.saveAndFlush(entity));
    }

    @Override
    public List<Indicator> findAll() {
        return indicators.findAllByOrderByIdAsc().stream().map(IndicatorPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<Indicator> findByCriterionId(Long criterionId) {
        return indicators.findByCriterion_IdOrderByIdAsc(criterionId).stream()
                .map(IndicatorPersistenceAdapter::toDomain).toList();
    };

    @Override
    public Optional<Indicator> findByIdAndCriterionId(
            Long indicatorId,
            Long criterionId
    ) {
        return indicators.findByIdAndCriterion_Id(indicatorId, criterionId)
                .map(IndicatorPersistenceAdapter::toDomain);
    }

    @Override
    public boolean existsByCriterionIdAndCodeAndIdNot(
            Long criterionId,
            String code,
            Long indicatorId
    ) {
        return indicators.existsByCriterion_IdAndCodeAndIdNot(
                criterionId,
                code,
                indicatorId
        );
    }

    private static Indicator toDomain(IndicatorJpaEntity entity) {
        return new Indicator(entity.getId(), entity.getCriterion().getId(), entity.getCode(), entity.getName(),
                entity.getUnit(), entity.getValueType(), entity.getMeasurementRole(), entity.getDescription());
    }
}
