package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.domain.model.ReserveDataStatus;
import com.fianceapp.api.financialassessment.domain.model.ReserveInput;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReserveResponse(Long assessmentId, BigDecimal availableReserveAmount,
                              LocalDate balanceAsOfDate, ReserveDataStatus dataStatus) {
    public static ReserveResponse from(ReserveInput reserve) {
        return new ReserveResponse(reserve.getAssessmentId(), reserve.getAvailableReserveAmount(),
                reserve.getBalanceAsOfDate(), reserve.getDataStatus());
    }

    public static ReserveResponse unknown(Long assessmentId) {
        return new ReserveResponse(assessmentId, null, null, ReserveDataStatus.UNKNOWN);
    }
}
