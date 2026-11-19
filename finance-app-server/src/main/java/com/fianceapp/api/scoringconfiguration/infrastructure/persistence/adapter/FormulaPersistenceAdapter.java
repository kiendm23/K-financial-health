package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.FormulaRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.Formula;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.FormulaJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataFormulaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class FormulaPersistenceAdapter implements FormulaRepository {
    private final SpringDataFormulaRepository formulas;

    public FormulaPersistenceAdapter(SpringDataFormulaRepository formulas) {
        this.formulas = formulas;
    }

    @Override
    public boolean existsByCodeAndVersion(String code, Integer version) {
        return formulas.existsByCodeAndVersion(code, version);
    }

    @Override
    @Transactional
    public Formula save(Formula formula) {
        FormulaJpaEntity entity = new FormulaJpaEntity(formula.getId(), formula.getCode(), formula.getVersion(),
                formula.getExpression(), formula.getImplementationKey(), formula.getInputSchema(), formula.getDescription());
        return toDomain(formulas.saveAndFlush(entity));
    }

    @Override
    public Optional<Formula> findById(Long id) {
        return formulas.findById(id).map(FormulaPersistenceAdapter::toDomain);
    }

    @Override
    public List<Formula> findAll() {
        return formulas.findAllByOrderByCodeAscVersionAscIdAsc().stream()
                .map(FormulaPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<Formula> findByCode(String code) {
        return formulas.findByCodeOrderByVersionAscIdAsc(code).stream()
                .map(FormulaPersistenceAdapter::toDomain).toList();
    }

    private static Formula toDomain(FormulaJpaEntity entity) {
        return new Formula(entity.getId(), entity.getCode(), entity.getVersion(), entity.getExpression(),
                entity.getImplementationKey(), entity.getInputSchema(), entity.getDescription());
    }
}
