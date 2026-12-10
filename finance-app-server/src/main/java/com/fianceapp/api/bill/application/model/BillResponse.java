package com.fianceapp.api.bill.application.model;

import com.fianceapp.api.bill.domain.model.Bill;
import com.fianceapp.api.bill.domain.model.BillSource;
import com.fianceapp.api.bill.domain.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BillResponse {
    private final Long id;
    private final Long userId;
    private final Long importJobId;
    private final String billName;
    private final BigDecimal amountDue;
    private final LocalDate dueDate;
    private final PaymentStatus paymentStatus;
    private final LocalDate fullyPaidAt;
    private final BillSource source;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static BillResponse from(Bill bill) {
        return new BillResponse(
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
}
