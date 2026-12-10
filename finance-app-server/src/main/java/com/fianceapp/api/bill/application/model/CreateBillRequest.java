package com.fianceapp.api.bill.application.model;

import com.fianceapp.api.bill.domain.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class CreateBillRequest {
    private final Long userId;
    private final String billName;
    private final BigDecimal amountDue;
    private final LocalDate dueDate;
    private final PaymentStatus paymentStatus;
    private final LocalDate fullyPaidAt;
}
