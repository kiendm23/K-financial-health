package com.fianceapp.api.bill.application.model;

import com.fianceapp.api.bill.domain.model.Bill;
import lombok.Getter;

import java.util.List;

@Getter
public class BillPage {
    private final List<Bill> items;
    private final long totalElements;

    public BillPage(List<Bill> items, long totalElements) {
        this.items = List.copyOf(items);
        this.totalElements = totalElements;
    }
}
