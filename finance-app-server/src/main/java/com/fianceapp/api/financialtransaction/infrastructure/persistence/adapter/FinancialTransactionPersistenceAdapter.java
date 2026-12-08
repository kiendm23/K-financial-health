package com.fianceapp.api.financialtransaction.infrastructure.persistence.adapter;

import com.fianceapp.api.financialtransaction.application.repository.FinancialTransactionRepository;
import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;
import com.fianceapp.api.financialtransaction.infrastructure.persistence.entity.FinancialTransactionJpaEntity;
import com.fianceapp.api.financialtransaction.infrastructure.persistence.repository.SpringDataFinancialTransactionRepository;

import java.util.Objects;

// TODO: Đăng ký @Repository sau khi hoàn thiện mapping và repository Spring Data.
public class FinancialTransactionPersistenceAdapter implements FinancialTransactionRepository {
    private final SpringDataFinancialTransactionRepository repository;

    public FinancialTransactionPersistenceAdapter(SpringDataFinancialTransactionRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public FinancialTransaction save(FinancialTransaction transaction) {
        // TODO: Chuyển sang entity, gọi repository.save rồi chuyển kết quả về domain.
        throw new UnsupportedOperationException("Chưa triển khai lưu giao dịch");
    }

    private FinancialTransactionJpaEntity toEntity(FinancialTransaction transaction) {
        // TODO: Ánh xạ domain sang entity.
        throw new UnsupportedOperationException("Chưa triển khai ánh xạ entity giao dịch");
    }

    private FinancialTransaction toDomain(FinancialTransactionJpaEntity entity) {
        // TODO: Khôi phục domain từ dữ liệu đã lưu.
        throw new UnsupportedOperationException("Chưa triển khai khôi phục domain giao dịch");
    }
}
