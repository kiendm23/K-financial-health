package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelVersionRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ScoringModelVersionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataScoringModelVersionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class ScoringModelVersionPersistenceAdapter implements ScoringModelVersionRepository {
    private final SpringDataScoringModelVersionRepository versions;

    public ScoringModelVersionPersistenceAdapter(SpringDataScoringModelVersionRepository versions) {
        this.versions = versions;
    }

    @Override
    public boolean existsByVersionCode(String versionCode) {
        return versions.existsByVersionCode(versionCode);
    }

    @Override
    public boolean existsByVersionCodeAndIdNot(String versionCode, Long id) {
        return versions.existsByVersionCodeAndIdNot(versionCode, id);
    }

    @Override
    @Transactional
    public ScoringModelVersion save(ScoringModelVersion version) {
        ScoringModelVersionJpaEntity entity = new ScoringModelVersionJpaEntity(version.getId(),
                version.getVersionCode(), version.getName(), version.getStatus(), version.getDescription(),
                version.getCreatedAt(), version.getPublishedAt());
        return toDomain(versions.saveAndFlush(entity));
    }

    @Override
    public Optional<ScoringModelVersion> findById(Long id) {
        return versions.findById(id).map(ScoringModelVersionPersistenceAdapter::toDomain);
    }

    @Override
    @Transactional
    public Optional<ScoringModelVersion> findByIdForUpdate(Long id) {
        return versions.findByIdForUpdate(id).map(ScoringModelVersionPersistenceAdapter::toDomain);
    }

    @Override
    public List<ScoringModelVersion> findAll() {
        return versions.findAllByOrderByCreatedAtDescIdDesc().stream()
                .map(ScoringModelVersionPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<ScoringModelVersion> findByStatus(ScoringModelVersionStatus status) {
        return versions.findByStatusOrderByCreatedAtDescIdDesc(status).stream()
                .map(ScoringModelVersionPersistenceAdapter::toDomain).toList();
    }

    private static ScoringModelVersion toDomain(ScoringModelVersionJpaEntity entity) {
        return new ScoringModelVersion(entity.getId(), entity.getVersionCode(), entity.getName(), entity.getStatus(),
                entity.getDescription(), entity.getCreatedAt(), entity.getPublishedAt());
    }
}
