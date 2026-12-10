package com.fianceapp.api.bill.application.model;

import com.fianceapp.api.bill.domain.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class UpdateBillRequest {
    private final Long userId;
    private final Long billId;
    private final String billName;
    private final boolean billNameProvided;
    private final BigDecimal amountDue;
    private final boolean amountDueProvided;
    private final LocalDate dueDate;
    private final boolean dueDateProvided;
    private final PaymentStatus paymentStatus;
    private final boolean paymentStatusProvided;
    private final LocalDate fullyPaidAt;
    private final boolean fullyPaidAtProvided;

    public boolean hasChanges() {
        return billNameProvided || amountDueProvided || dueDateProvided
                || paymentStatusProvided || fullyPaidAtProvided;
    }
}
