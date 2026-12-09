package com.fianceapp.api.financialtransaction.application.exception;

public class FinancialTransactionNotFoundException extends RuntimeException {
    public FinancialTransactionNotFoundException(Long transactionId) {
        super("Không tìm thấy giao dịch có ID: " + transactionId);
    }
}
