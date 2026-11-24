package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.IndicatorJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataIndicatorRepository extends JpaRepository<IndicatorJpaEntity, Long> {
    boolean existsByCriterion_IdAndCode(Long criterionId, String code);

    List<IndicatorJpaEntity> findAllByOrderByIdAsc();

    List<IndicatorJpaEntity> findByCriterion_IdOrderByIdAsc(Long criterionId);
}
