package com.fianceapp.api.financialassessment.infrastructure.persistence.repository;

import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.AssessmentBillJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataAssessmentBillRepository extends JpaRepository<AssessmentBillJpaEntity, Long> {
    boolean existsByAssessmentId(Long assessmentId);

    List<AssessmentBillJpaEntity> findByAssessmentIdOrderByDueDateAscIdAsc(Long assessmentId);
}
