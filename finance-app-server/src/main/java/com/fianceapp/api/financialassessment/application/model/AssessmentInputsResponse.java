package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.domain.model.MonthlyInput;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AssessmentInputsResponse(AssessmentResponse assessment, List<Month> monthlyInputs,
                                       ReserveResponse reserve, List<BillSummary> bills, String inputRevision,
                                       AssessmentValidationResponse validation) {
    public AssessmentInputsResponse {
        monthlyInputs = List.copyOf(monthlyInputs);
        bills = List.copyOf(bills);
    }

    public record Month(LocalDate monthStart,
                        BigDecimal incomeAmount,
                        BigDecimal expenseAmount,
                        BigDecimal essentialExpenseAmount,
                        long unclassifiedExpenseCount,
                        boolean confirmed) {
        public static Month from(MonthlyFinancialSummary currentTotals, MonthlyInput savedConfirmation) {
            LocalDate monthStart = currentTotals.monthStart();
            boolean confirmed = false;
            if (savedConfirmation != null && savedConfirmation.monthStart().equals(monthStart)) {
                confirmed = savedConfirmation.confirms(
                        currentTotals.incomeAmount(),
                        currentTotals.expenseAmount(),
                        currentTotals.essentialExpenseAmount());
            }

            return new Month(
                    monthStart,
                    currentTotals.incomeAmount(),
                    currentTotals.expenseAmount(),
                    currentTotals.essentialExpenseAmount(),
                    currentTotals.unclassifiedExpenseCount(),
                    confirmed);
        }
    }
}
