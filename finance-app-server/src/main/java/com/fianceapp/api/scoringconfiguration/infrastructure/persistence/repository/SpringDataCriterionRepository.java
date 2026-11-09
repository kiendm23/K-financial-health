package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.CriterionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCriterionRepository extends JpaRepository<CriterionJpaEntity, Long> {
    boolean existsByCode(String code);
}
