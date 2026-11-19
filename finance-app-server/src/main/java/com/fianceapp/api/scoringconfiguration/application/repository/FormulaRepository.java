package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.Formula;

import java.util.List;
import java.util.Optional;

public interface FormulaRepository {
    boolean existsByCodeAndVersion(String code, Integer version);

    Formula save(Formula formula);

    Optional<Formula> findById(Long id);

    List<Formula> findAll();

    List<Formula> findByCode(String code);
}
