package com.fianceapp.api.financialassessment.infrastructure.persistence.repository;

import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.FinancialAssessmentJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataFinancialAssessmentRepository extends JpaRepository<FinancialAssessmentJpaEntity, Long> {
    @Query("""
            select a from FinancialAssessmentJpaEntity a
            where a.userId = :userId and (:status is null or a.status = :status)
            """)
    Page<FinancialAssessmentJpaEntity> findByUserIdAndFilters(
            @Param("userId") Long userId,
            @Param("status") AssessmentStatus status,
            Pageable pageable);

    Optional<FinancialAssessmentJpaEntity> findByIdAndUserId(Long assessmentId, Long userId);

    @Query("""
            select a from FinancialAssessmentJpaEntity a
            where a.id = :assessmentId and a.userId = :userId
              and exists (select b.id from AssessmentBillJpaEntity b where b.assessmentId = a.id)
            """)
    Optional<FinancialAssessmentJpaEntity> findCapturedByIdAndUserId(
            @Param("assessmentId") Long assessmentId,
            @Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from FinancialAssessmentJpaEntity a where a.id = :assessmentId and a.userId = :userId")
    Optional<FinancialAssessmentJpaEntity> findByIdAndUserIdForUpdate(
            @Param("assessmentId") Long assessmentId,
            @Param("userId") Long userId);
}
