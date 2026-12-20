package com.fianceapp.api.assessmentscoring.infrastructure.persistence.repository;

import com.fianceapp.api.assessmentscoring.infrastructure.persistence.entity.CriterionResultJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SpringDataCriterionResultRepository extends JpaRepository<CriterionResultJpaEntity, Long> {
    @Query("""
            select r.id as id, r.modelCriterionId as modelCriterionId, c.code as code, c.name as name,
                   r.score as score, r.weightUsed as weightUsed, r.weightedScore as weightedScore
            from CriterionResultJpaEntity r
            join ModelCriterionJpaEntity mc on mc.id = r.modelCriterionId
            join mc.criterion c
            where r.assessmentId = :assessmentId and r.calculationStatus = 'SCORED'
            order by r.id
            """)
    List<ResultRow> findResults(@Param("assessmentId") long assessmentId);

    interface ResultRow {
        Long getId();
        Long getModelCriterionId();
        String getCode();
        String getName();
        BigDecimal getScore();
        BigDecimal getWeightUsed();
        BigDecimal getWeightedScore();
    }
}
