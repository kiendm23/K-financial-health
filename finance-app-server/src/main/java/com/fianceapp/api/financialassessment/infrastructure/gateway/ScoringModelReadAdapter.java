package com.fianceapp.api.financialassessment.infrastructure.gateway;

import com.fianceapp.api.financialassessment.application.gateway.ScoringModelGateway;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.usecase.ValidateScoringModelVersionUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ScoringModelVersionJpaEntity;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository.SpringDataScoringModelVersionRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class ScoringModelReadAdapter implements ScoringModelGateway {
    private final SpringDataScoringModelVersionRepository versions;
    private final ValidateScoringModelVersionUseCase validation;

    public ScoringModelReadAdapter(SpringDataScoringModelVersionRepository versions,
                                   ValidateScoringModelVersionUseCase validation) {
        this.versions = versions;
        this.validation = validation;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<Long> findApplicableVersionId() {
        return versions.findFirstByStatusOrderByPublishedAtDescIdDesc(ScoringModelVersionStatus.PUBLISHED)
                .map(ScoringModelVersionJpaEntity::getId)
                .filter(this::hasValidConfiguration);
    }

    private boolean hasValidConfiguration(Long versionId) {
        try {
            return validation.validate(versionId).valid();
        } catch (ScoringModelVersionNotFoundException exception) {
            return false;
        }
    }
}
