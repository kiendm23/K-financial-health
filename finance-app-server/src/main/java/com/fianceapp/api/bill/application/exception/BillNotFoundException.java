package com.fianceapp.api.bill.application.exception;

public class BillNotFoundException extends RuntimeException {
    public BillNotFoundException(Long billId) {
        super("Không tìm thấy khoản phải thanh toán có ID: " + billId);
    }
}
