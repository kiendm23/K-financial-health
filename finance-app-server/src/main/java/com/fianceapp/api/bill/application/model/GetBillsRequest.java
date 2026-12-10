package com.fianceapp.api.bill.application.model;

import com.fianceapp.api.bill.domain.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class GetBillsRequest {
    private final Long userId;
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final PaymentStatus paymentStatus;
    private final int page;
    private final int size;
}
