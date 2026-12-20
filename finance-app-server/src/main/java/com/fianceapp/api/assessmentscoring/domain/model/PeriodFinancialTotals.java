package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public record PeriodFinancialTotals(BigDecimal totalIncome, BigDecimal totalExpense,
                                    BigDecimal totalEssentialExpense, int deficitMonthCount,
                                    List<BigDecimal> monthlyIncomeAmounts) {
    public PeriodFinancialTotals {
        monthlyIncomeAmounts = List.copyOf(monthlyIncomeAmounts);
    }

    public int monthCount() {
        return monthlyIncomeAmounts.size();
    }

    public static PeriodFinancialTotals from(ScoringInputs inputs) {
        var months = inputs.months();
        if (months.isEmpty()) {
            throw new IllegalArgumentException("Bản chốt chưa có số liệu tháng để tổng hợp");
        }

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        BigDecimal totalEssentialExpense = BigDecimal.ZERO;
        int deficitMonthCount = 0;
        var monthlyIncomeAmounts = new ArrayList<BigDecimal>(months.size());

        for (var month : months) {
            BigDecimal income = month.incomeAmount();
            BigDecimal expense = month.expenseAmount();
            BigDecimal essentialExpense = month.essentialExpenseAmount();
            if (income == null || expense == null || essentialExpense == null) {
                throw new IllegalArgumentException("Tháng " + month.monthStart() + " thiếu số liệu thu chi đã chốt");
            }

            totalIncome = totalIncome.add(income);
            totalExpense = totalExpense.add(expense);
            totalEssentialExpense = totalEssentialExpense.add(essentialExpense);
            monthlyIncomeAmounts.add(income);

            if (expense.compareTo(income) > 0) {
                deficitMonthCount++;
            }
        }

        return new PeriodFinancialTotals(totalIncome, totalExpense, totalEssentialExpense,
                deficitMonthCount, monthlyIncomeAmounts);
    }
}
