package com.fianceapp.api.financialassessment.application.gateway;

import com.fianceapp.api.financialassessment.application.model.BillSummary;
import com.fianceapp.api.financialassessment.application.model.MonthlyFinancialSummary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface FinancialDataGateway {
    List<BillSummary> getDueBills(Long userId, LocalDate periodStart, LocalDate periodEnd, LocalDateTime dataCutoffAt);

    List<MonthlyFinancialSummary> getMonthlySummaries(Long userId, LocalDate periodStart,
                                                       LocalDate periodEnd, LocalDateTime dataCutoffAt);
}
