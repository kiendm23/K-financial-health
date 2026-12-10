package com.fianceapp.api.bill.infrastructure.persistence.adapter;

import com.fianceapp.api.bill.application.model.BillPage;
import com.fianceapp.api.bill.application.repository.BillRepository;
import com.fianceapp.api.bill.domain.model.Bill;
import com.fianceapp.api.bill.domain.model.PaymentStatus;
import com.fianceapp.api.bill.infrastructure.persistence.entity.BillJpaEntity;
import com.fianceapp.api.bill.infrastructure.persistence.repository.SpringDataBillRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@Repository
public class BillPersistenceAdapter implements BillRepository {
    private final SpringDataBillRepository repository;

    public BillPersistenceAdapter(SpringDataBillRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    @Transactional
    public Bill save(Bill bill) {
        return toDomain(repository.saveAndFlush(toEntity(bill)));
    }

    @Override
    @Transactional(readOnly = true)
    public BillPage findByUserId(Long userId, LocalDate fromDate, LocalDate toDate,
                                 PaymentStatus paymentStatus, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dueDate", "id"));
        var result = repository.findByUserIdAndFilters(userId, fromDate, toDate, paymentStatus, pageable);
        return new BillPage(result.getContent().stream().map(this::toDomain).toList(), result.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Bill> findByIdAndUserId(Long billId, Long userId) {
        return repository.findByIdAndUserId(billId, userId).map(this::toDomain);
    }

    @Override
    @Transactional
    public Optional<Bill> findByIdAndUserIdForUpdate(Long billId, Long userId) {
        return repository.findByIdAndUserIdForUpdate(billId, userId).map(this::toDomain);
    }

    private BillJpaEntity toEntity(Bill bill) {
        return new BillJpaEntity(
                bill.getId(),
                bill.getUserId(),
                bill.getImportJobId(),
                bill.getBillName(),
                bill.getAmountDue(),
                bill.getDueDate(),
                bill.getPaymentStatus(),
                bill.getFullyPaidAt(),
                bill.getSource(),
                bill.getCreatedAt(),
                bill.getUpdatedAt());
    }

    private Bill toDomain(BillJpaEntity entity) {
        return new Bill(
                entity.getId(),
                entity.getUserId(),
                entity.getImportJobId(),
                entity.getBillName(),
                entity.getAmountDue(),
                entity.getDueDate(),
                entity.getPaymentStatus(),
                entity.getFullyPaidAt(),
                entity.getSource(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
