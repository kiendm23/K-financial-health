package com.fianceapp.api.financialassessment.application.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyFinancialSummary(LocalDate monthStart, BigDecimal incomeAmount,
                                      BigDecimal expenseAmount, BigDecimal essentialExpenseAmount,
                                      long unclassifiedExpenseCount) {
    public MonthlyFinancialSummary {
        incomeAmount = incomeAmount.setScale(2);
        expenseAmount = expenseAmount.setScale(2);
        essentialExpenseAmount = unclassifiedExpenseCount > 0 ? null : essentialExpenseAmount.setScale(2);
    }

    public static MonthlyFinancialSummary empty(LocalDate monthStart) {
        return new MonthlyFinancialSummary(monthStart, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
    }
}
