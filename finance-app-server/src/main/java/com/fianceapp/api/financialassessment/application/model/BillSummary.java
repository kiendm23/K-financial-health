package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.domain.model.AssessmentBill;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillSummary(Long sourceBillId, String billName, BigDecimal amountDue, LocalDate dueDate,
                          String paymentStatus, LocalDate fullyPaidAt) {
    public AssessmentBill toAssessmentBill() {
        return new AssessmentBill(sourceBillId, billName, amountDue, dueDate, paymentStatus, fullyPaidAt);
    }
}
