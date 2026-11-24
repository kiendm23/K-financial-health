package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.CriterionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataCriterionRepository extends JpaRepository<CriterionJpaEntity, Long> {
    boolean existsByCode(String code);

    List<CriterionJpaEntity> findByStatus(ActivationStatus status);
}
