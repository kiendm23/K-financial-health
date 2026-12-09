package com.fianceapp.api.financialtransaction.application.model;

import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;
import lombok.Getter;

import java.util.List;

@Getter
public class FinancialTransactionPage {
    private final List<FinancialTransaction> items;
    private final long totalElements;

    public FinancialTransactionPage(List<FinancialTransaction> items, long totalElements) {
        this.items = List.copyOf(items);
        this.totalElements = totalElements;
    }
}
