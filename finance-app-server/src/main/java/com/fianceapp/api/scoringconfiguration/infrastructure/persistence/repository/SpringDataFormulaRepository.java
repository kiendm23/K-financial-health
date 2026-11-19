package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.FormulaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataFormulaRepository extends JpaRepository<FormulaJpaEntity, Long> {
    boolean existsByCodeAndVersion(String code, Integer version);

    List<FormulaJpaEntity> findAllByOrderByCodeAscVersionAscIdAsc();

    List<FormulaJpaEntity> findByCodeOrderByVersionAscIdAsc(String code);
}
