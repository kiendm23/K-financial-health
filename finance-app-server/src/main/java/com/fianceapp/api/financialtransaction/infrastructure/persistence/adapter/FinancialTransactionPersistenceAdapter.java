package com.fianceapp.api.financialtransaction.infrastructure.persistence.adapter;

import com.fianceapp.api.financialtransaction.application.repository.FinancialTransactionRepository;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionPage;
import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;
import com.fianceapp.api.financialtransaction.infrastructure.persistence.entity.FinancialTransactionJpaEntity;
import com.fianceapp.api.financialtransaction.infrastructure.persistence.repository.SpringDataFinancialTransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@Repository
public class FinancialTransactionPersistenceAdapter implements FinancialTransactionRepository {
    private final SpringDataFinancialTransactionRepository repository;

    public FinancialTransactionPersistenceAdapter(SpringDataFinancialTransactionRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    @Transactional
    public FinancialTransaction save(FinancialTransaction transaction) {
        return toDomain(repository.saveAndFlush(toEntity(transaction)));
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialTransactionPage findByUserId(Long userId, LocalDate fromDate, LocalDate toDate, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "transactionDate", "id"));
        var result = repository.findByUserIdAndDateRange(userId, fromDate, toDate, pageable);
        return new FinancialTransactionPage(result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FinancialTransaction> findByIdAndUserId(Long transactionId, Long userId) {
        return repository.findByIdAndUserId(transactionId, userId).map(this::toDomain);
    }

    @Override
    @Transactional
    public Optional<FinancialTransaction> findByIdAndUserIdForUpdate(Long transactionId, Long userId) {
        return repository.findByIdAndUserIdForUpdate(transactionId, userId).map(this::toDomain);
    }

    @Override
    @Transactional
    public boolean deleteByIdAndUserId(Long transactionId, Long userId) {
        return repository.deleteByIdAndUserId(transactionId, userId) == 1;
    }

    private FinancialTransactionJpaEntity toEntity(FinancialTransaction transaction) {
        return new FinancialTransactionJpaEntity(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getImportJobId(),
                transaction.getTransactionDate(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getIsEssential(),
                transaction.getSource(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }

    private FinancialTransaction toDomain(FinancialTransactionJpaEntity entity) {
        return new FinancialTransaction(
                entity.getId(),
                entity.getUserId(),
                entity.getImportJobId(),
                entity.getTransactionDate(),
                entity.getTransactionType(),
                entity.getAmount(),
                entity.getIsEssential(),
                entity.getSource(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
