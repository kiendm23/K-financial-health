package com.fianceapp.api.financialassessment.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AssessmentBill(Long sourceBillId,
                             String billName,
                             BigDecimal amountDue,
                             LocalDate dueDate,
                             String paymentStatus,
                             LocalDate fullyPaidAt) {
}
