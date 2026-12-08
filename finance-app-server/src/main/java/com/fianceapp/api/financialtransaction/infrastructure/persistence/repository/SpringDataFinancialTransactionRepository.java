package com.fianceapp.api.financialtransaction.infrastructure.persistence.repository;

import com.fianceapp.api.financialtransaction.infrastructure.persistence.entity.FinancialTransactionJpaEntity;

// TODO: Kế thừa JpaRepository<FinancialTransactionJpaEntity, Long> sau khi entity được mapping.
// Chưa đăng ký repository Spring Data khi entity còn là bộ khung.
public interface SpringDataFinancialTransactionRepository {
    FinancialTransactionJpaEntity save(FinancialTransactionJpaEntity entity);
}
