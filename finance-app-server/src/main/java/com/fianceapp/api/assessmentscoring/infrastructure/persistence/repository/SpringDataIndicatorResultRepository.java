package com.fianceapp.api.assessmentscoring.infrastructure.persistence.repository;

import com.fianceapp.api.assessmentscoring.infrastructure.persistence.entity.IndicatorResultJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SpringDataIndicatorResultRepository extends JpaRepository<IndicatorResultJpaEntity, Long> {
    @Query("""
            select r.criterionResultId as criterionResultId, r.modelIndicatorId as modelIndicatorId,
                   i.code as code, i.name as name, i.unit as unit, r.numericValue as numericValue,
                   r.normalizedScore as normalizedScore
            from IndicatorResultJpaEntity r
            join ModelIndicatorJpaEntity mi on mi.id = r.modelIndicatorId
            join mi.indicator i
            where r.criterionResultId in :criterionResultIds and r.calculationStatus = 'CALCULATED'
            order by r.id
            """)
    List<ResultRow> findResults(@Param("criterionResultIds") List<Long> criterionResultIds);

    interface ResultRow {
        Long getCriterionResultId();
        Long getModelIndicatorId();
        String getCode();
        String getName();
        String getUnit();
        BigDecimal getNumericValue();
        BigDecimal getNormalizedScore();
    }
}
