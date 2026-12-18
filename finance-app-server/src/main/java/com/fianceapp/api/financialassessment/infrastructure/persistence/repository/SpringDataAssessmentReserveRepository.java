package com.fianceapp.api.financialassessment.infrastructure.persistence.repository;

import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.AssessmentReserveJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAssessmentReserveRepository extends JpaRepository<AssessmentReserveJpaEntity, Long> {
}
