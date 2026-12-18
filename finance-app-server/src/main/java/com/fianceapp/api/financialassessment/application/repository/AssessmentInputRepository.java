package com.fianceapp.api.financialassessment.application.repository;

import com.fianceapp.api.financialassessment.domain.model.AssessmentBill;
import com.fianceapp.api.financialassessment.domain.model.MonthlyInput;
import com.fianceapp.api.financialassessment.domain.model.ReserveInput;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AssessmentInputRepository {
    void saveConfirmedMonth(Long assessmentId, MonthlyInput month);

    void unconfirmMonth(Long assessmentId, LocalDate monthStart);

    boolean hasCapturedInputs(Long assessmentId);

    void saveCapturedBills(Long assessmentId, List<AssessmentBill> capturedBills);

    List<AssessmentBill> findCapturedBills(Long assessmentId, Long userId);

    Map<LocalDate, MonthlyInput> findConfirmedMonths(Long assessmentId);

    Optional<ReserveInput> findReserve(Long assessmentId, Long userId);

    ReserveInput saveReserve(ReserveInput reserve, Long userId);
}
