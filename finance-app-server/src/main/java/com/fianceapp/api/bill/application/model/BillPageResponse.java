package com.fianceapp.api.bill.application.model;

import lombok.Getter;

import java.util.List;

@Getter
public class BillPageResponse {
    private final List<BillResponse> items;
    private final int page;
    private final int size;
    private final long totalElements;
    private final long totalPages;

    public BillPageResponse(BillPage result, int page, int size) {
        this.items = result.getItems().stream().map(BillResponse::from).toList();
        this.page = page;
        this.size = size;
        this.totalElements = result.getTotalElements();
        this.totalPages = totalElements / size + (totalElements % size == 0 ? 0 : 1);
    }
}
