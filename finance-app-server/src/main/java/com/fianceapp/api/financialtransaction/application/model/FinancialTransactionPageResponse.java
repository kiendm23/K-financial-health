package com.fianceapp.api.financialtransaction.application.model;

import lombok.Getter;

import java.util.List;

@Getter
public class FinancialTransactionPageResponse {
    private final List<FinancialTransactionResponse> items;
    private final int page;
    private final int size;
    private final long totalElements;
    private final long totalPages;

    public FinancialTransactionPageResponse(FinancialTransactionPage result, int page, int size) {
        this.items = result.getItems().stream().map(FinancialTransactionResponse::from).toList();
        this.page = page;
        this.size = size;
        this.totalElements = result.getTotalElements();
        this.totalPages = totalElements / size + (totalElements % size == 0 ? 0 : 1);
    }
}
