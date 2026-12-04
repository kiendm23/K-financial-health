package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ScoringRuleJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataScoringRuleRepository extends JpaRepository<ScoringRuleJpaEntity, Long> {
    boolean existsByCodeAndVersion(String code, Integer version);

    @Override
    @EntityGraph(attributePaths = "points")
    Optional<ScoringRuleJpaEntity> findById(Long id);

    @EntityGraph(attributePaths = "points")
    List<ScoringRuleJpaEntity> findAllByOrderByCodeAscVersionAscIdAsc();
}
