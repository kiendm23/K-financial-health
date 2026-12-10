package com.fianceapp.api.bill.infrastructure.persistence.repository;

import com.fianceapp.api.bill.domain.model.PaymentStatus;
import com.fianceapp.api.bill.infrastructure.persistence.entity.BillJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface SpringDataBillRepository extends JpaRepository<BillJpaEntity, Long> {
    @Query("""
            select b from BillJpaEntity b
            where b.userId = :userId
              and (:fromDate is null or b.dueDate >= :fromDate)
              and (:toDate is null or b.dueDate <= :toDate)
              and (:paymentStatus is null or b.paymentStatus = :paymentStatus)
            """)
    Page<BillJpaEntity> findByUserIdAndFilters(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            Pageable pageable);

    Optional<BillJpaEntity> findByIdAndUserId(Long billId, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BillJpaEntity b where b.id = :billId and b.userId = :userId")
    Optional<BillJpaEntity> findByIdAndUserIdForUpdate(
            @Param("billId") Long billId,
            @Param("userId") Long userId);
}
