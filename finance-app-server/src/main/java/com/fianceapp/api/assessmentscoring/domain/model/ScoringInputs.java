package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ScoringInputs(long assessmentId, long modelVersionId, LocalDate periodStart, LocalDate periodEnd,
                            LocalDateTime dataCutoffAt, List<Month> months, BigDecimal availableReserveAmount,
                            LocalDate reserveBalanceAsOfDate, List<Bill> bills) {
    public ScoringInputs {
        months = List.copyOf(months);
        bills = List.copyOf(bills);
    }

    public record Month(LocalDate monthStart, BigDecimal incomeAmount, BigDecimal expenseAmount,
                        BigDecimal essentialExpenseAmount) {
    }

    public record Bill(Long sourceBillId, LocalDate dueDate, String paymentStatus, LocalDate fullyPaidAt) {
    }
}
