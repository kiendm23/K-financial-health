package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.Criterion;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.CriterionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataCriterionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CriterionPersistenceAdapter implements CriterionRepository {


    public final SpringDataCriterionRepository springDataCriterionRepository;

    public CriterionPersistenceAdapter(SpringDataCriterionRepository springDataCriterionRepository) {
        this.springDataCriterionRepository = springDataCriterionRepository;
    }

    @Override
    public List<Criterion> findByStatus(ActivationStatus status) {
        return springDataCriterionRepository.findByStatus(status)
                .stream()
                .map( entity -> new Criterion(
                        entity.getId(),
                        entity.getCode(),
                        entity.getName(),
                        entity.getStatus(),
                        entity.getDescription()
                ))
                .toList();
    }
    @Override
    public boolean existByCode(String code) {
        return springDataCriterionRepository.existsByCode(code);
    }

    @Override
    public boolean existsById(Long id) {
        return springDataCriterionRepository.existsById(id);
    }

    @Override
    public Optional<Criterion> findById(Long id) {
        return springDataCriterionRepository.findById(id).map(entity -> new Criterion(
                entity.getId(), entity.getCode(), entity.getName(), entity.getStatus(), entity.getDescription()
        ));
    }

    @Override
    public List<Criterion> findAll() {
        return springDataCriterionRepository.findAll()
                .stream()
                .map(entity -> new Criterion(
                        entity.getId(),
                        entity.getCode(),
                        entity.getName(),
                        entity.getStatus(),
                        entity.getDescription()
                )).toList();
    }

    @Override
    public Criterion save(Criterion criterion) {
        CriterionJpaEntity entity = new CriterionJpaEntity(
                criterion.getCode(),
                criterion.getName(),
                criterion.getStatus(),
                criterion.getDescription()
        );

        CriterionJpaEntity savedEntity = springDataCriterionRepository.save(entity);
        return new Criterion(
                savedEntity.getId(),
                savedEntity.getCode(),
                savedEntity.getName(),
                savedEntity.getStatus(),
                savedEntity.getDescription()
        );
    }
}
