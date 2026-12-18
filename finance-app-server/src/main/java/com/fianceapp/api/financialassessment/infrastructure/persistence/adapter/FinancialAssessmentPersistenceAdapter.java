package com.fianceapp.api.financialassessment.infrastructure.persistence.adapter;

import com.fianceapp.api.financialassessment.application.model.AssessmentPage;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;
import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.FinancialAssessmentJpaEntity;
import com.fianceapp.api.financialassessment.infrastructure.persistence.repository.SpringDataFinancialAssessmentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class FinancialAssessmentPersistenceAdapter implements FinancialAssessmentRepository {
    private final SpringDataFinancialAssessmentRepository repository;

    public FinancialAssessmentPersistenceAdapter(SpringDataFinancialAssessmentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public FinancialAssessment save(FinancialAssessment assessment) {
        if (assessment.getId() == null) {
            return toDomain(repository.saveAndFlush(new FinancialAssessmentJpaEntity(assessment)));
        }

        var entity = repository.findByIdAndUserIdForUpdate(assessment.getId(), assessment.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kỳ đánh giá"));
        entity.updateProgress(assessment);
        repository.flush();
        return toDomain(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentPage findByUserId(Long userId, AssessmentStatus status, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        var result = repository.findByUserIdAndFilters(userId, status, pageable);
        return new AssessmentPage(result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FinancialAssessment> findByIdAndUserId(Long assessmentId, Long userId) {
        return repository.findByIdAndUserId(assessmentId, userId).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FinancialAssessment> findCapturedByIdAndUserId(Long assessmentId, Long userId) {
        return repository.findCapturedByIdAndUserId(assessmentId, userId).map(this::toDomain);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<FinancialAssessment> findByIdAndUserIdForUpdate(Long assessmentId, Long userId) {
        return repository.findByIdAndUserIdForUpdate(assessmentId, userId).map(this::toDomain);
    }

    private FinancialAssessment toDomain(FinancialAssessmentJpaEntity entity) {
        return new FinancialAssessment(
                entity.getId(),
                entity.getUserId(),
                entity.getModelVersionId(),
                entity.getPeriodStart(),
                entity.getPeriodEnd(),
                entity.getDataCutoffAt(),
                entity.getStatus(),
                entity.getTotalScore(),
                entity.getCreatedAt(),
                entity.getCompletedAt());
    }
}
