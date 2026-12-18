package com.fianceapp.api.financialassessment.application.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConfirmMonthRequest(Long userId,
                                  Long assessmentId,
                                  LocalDate monthStart,
                                  boolean confirmed,
                                  BigDecimal incomeAmount,
                                  BigDecimal expenseAmount,
                                  BigDecimal essentialExpenseAmount) {
}
