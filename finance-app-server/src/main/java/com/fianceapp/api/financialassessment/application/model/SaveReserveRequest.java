package com.fianceapp.api.financialassessment.application.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaveReserveRequest(Long userId, Long assessmentId, BigDecimal availableReserveAmount,
                                 LocalDate balanceAsOfDate) {
}
