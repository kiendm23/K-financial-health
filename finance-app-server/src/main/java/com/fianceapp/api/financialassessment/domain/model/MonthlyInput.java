package com.fianceapp.api.financialassessment.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyInput(LocalDate monthStart,
                           BigDecimal incomeAmount,
                           BigDecimal expenseAmount,
                           BigDecimal essentialExpenseAmount,
                           boolean confirmed) {
    public boolean confirms(BigDecimal incomeToCompare, BigDecimal expenseToCompare,
                            BigDecimal essentialExpenseToCompare) {
        if (!confirmed) {
            return false;
        }

        boolean incomeMatches = sameAmount(incomeAmount, incomeToCompare);
        boolean expenseMatches = sameAmount(expenseAmount, expenseToCompare);
        boolean essentialExpenseMatches = sameAmount(essentialExpenseAmount, essentialExpenseToCompare);
        return incomeMatches && expenseMatches && essentialExpenseMatches;
    }

    private static boolean sameAmount(BigDecimal recordedAmount, BigDecimal amountToCompare) {
        if (recordedAmount == null || amountToCompare == null) {
            return recordedAmount == null && amountToCompare == null;
        }

        return recordedAmount.compareTo(amountToCompare) == 0;
    }
}
