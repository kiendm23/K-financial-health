package com.fianceapp.api.financialtransaction.application.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class GetFinancialTransactionsRequest {
    private final Long userId;
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final int page;
    private final int size;
}
