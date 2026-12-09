package com.fianceapp.api.financialtransaction.infrastructure.persistence.repository;

import com.fianceapp.api.financialtransaction.infrastructure.persistence.entity.FinancialTransactionJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface SpringDataFinancialTransactionRepository extends JpaRepository<FinancialTransactionJpaEntity, Long> {
    @Query("""
            select t from FinancialTransactionJpaEntity t
            where t.userId = :userId
              and (:fromDate is null or t.transactionDate >= :fromDate)
              and (:toDate is null or t.transactionDate <= :toDate)
            """)
    Page<FinancialTransactionJpaEntity> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable);

    Optional<FinancialTransactionJpaEntity> findByIdAndUserId(Long transactionId, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select t from FinancialTransactionJpaEntity t
            where t.id = :transactionId and t.userId = :userId
            """)
    Optional<FinancialTransactionJpaEntity> findByIdAndUserIdForUpdate(
            @Param("transactionId") Long transactionId,
            @Param("userId") Long userId);

    @Modifying(flushAutomatically = true)
    @Query("""
            delete from FinancialTransactionJpaEntity t
            where t.id = :transactionId and t.userId = :userId
            """)
    int deleteByIdAndUserId(@Param("transactionId") Long transactionId, @Param("userId") Long userId);
}
