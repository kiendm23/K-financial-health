package com.fianceapp.api.bill.application.repository;

import com.fianceapp.api.bill.application.model.BillPage;
import com.fianceapp.api.bill.domain.model.Bill;
import com.fianceapp.api.bill.domain.model.PaymentStatus;

import java.time.LocalDate;
import java.util.Optional;

public interface BillRepository {
    Bill save(Bill bill);

    BillPage findByUserId(Long userId, LocalDate fromDate, LocalDate toDate,
                          PaymentStatus paymentStatus, int page, int size);

    Optional<Bill> findByIdAndUserId(Long billId, Long userId);

    Optional<Bill> findByIdAndUserIdForUpdate(Long billId, Long userId);
}
