package com.fianceapp.api.financialassessment.infrastructure.persistence.repository;

import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.AssessmentMonthlyInputJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SpringDataAssessmentMonthlyInputRepository extends JpaRepository<AssessmentMonthlyInputJpaEntity, Long> {
    Optional<AssessmentMonthlyInputJpaEntity> findByAssessmentIdAndMonthStart(Long assessmentId, LocalDate monthStart);

    List<AssessmentMonthlyInputJpaEntity> findByAssessmentIdAndConfirmedTrue(Long assessmentId);
}
