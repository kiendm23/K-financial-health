package com.fianceapp.api.financialassessment.infrastructure.persistence.adapter;

import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import com.fianceapp.api.financialassessment.application.repository.AssessmentInputRepository;
import com.fianceapp.api.financialassessment.domain.model.AssessmentBill;
import com.fianceapp.api.financialassessment.domain.model.MonthlyInput;
import com.fianceapp.api.financialassessment.domain.model.ReserveInput;
import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.AssessmentBillJpaEntity;
import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.AssessmentMonthlyInputJpaEntity;
import com.fianceapp.api.financialassessment.infrastructure.persistence.entity.AssessmentReserveJpaEntity;
import com.fianceapp.api.financialassessment.infrastructure.persistence.repository.SpringDataAssessmentBillRepository;
import com.fianceapp.api.financialassessment.infrastructure.persistence.repository.SpringDataAssessmentMonthlyInputRepository;
import com.fianceapp.api.financialassessment.infrastructure.persistence.repository.SpringDataAssessmentReserveRepository;
import com.fianceapp.api.financialassessment.infrastructure.persistence.repository.SpringDataFinancialAssessmentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AssessmentInputPersistenceAdapter implements AssessmentInputRepository {
    private final SpringDataFinancialAssessmentRepository assessments;
    private final SpringDataAssessmentReserveRepository reserves;
    private final SpringDataAssessmentMonthlyInputRepository monthlyInputs;
    private final SpringDataAssessmentBillRepository bills;

    public AssessmentInputPersistenceAdapter(SpringDataFinancialAssessmentRepository assessments,
                                             SpringDataAssessmentReserveRepository reserves,
                                             SpringDataAssessmentMonthlyInputRepository monthlyInputs,
                                             SpringDataAssessmentBillRepository bills) {
        this.assessments = assessments;
        this.reserves = reserves;
        this.monthlyInputs = monthlyInputs;
        this.bills = bills;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<LocalDate, MonthlyInput> findConfirmedMonths(Long assessmentId) {
        var confirmed = new HashMap<LocalDate, MonthlyInput>();
        for (var row : monthlyInputs.findByAssessmentIdAndConfirmedTrue(assessmentId)) {
            confirmed.put(row.getMonthStart(), new MonthlyInput(row.getMonthStart(), row.getIncomeAmount(),
                    row.getExpenseAmount(), row.getEssentialExpenseAmount(), row.isConfirmed()));
        }
        return confirmed;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveConfirmedMonth(Long assessmentId, MonthlyInput month) {
        var row = monthlyInputs.findByAssessmentIdAndMonthStart(assessmentId, month.monthStart())
                .orElseGet(() -> new AssessmentMonthlyInputJpaEntity(assessmentId, month.monthStart()));
        row.confirm(month);
        monthlyInputs.save(row);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void unconfirmMonth(Long assessmentId, LocalDate monthStart) {
        monthlyInputs.findByAssessmentIdAndMonthStart(assessmentId, monthStart)
                .ifPresent(AssessmentMonthlyInputJpaEntity::unconfirm);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasCapturedInputs(Long assessmentId) {
        return bills.existsByAssessmentId(assessmentId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveCapturedBills(Long assessmentId, List<AssessmentBill> capturedBills) {
        var rows = capturedBills.stream()
                .map(bill -> new AssessmentBillJpaEntity(assessmentId, bill))
                .toList();
        bills.saveAll(rows);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentBill> findCapturedBills(Long assessmentId, Long userId) {
        assessments.findByIdAndUserId(assessmentId, userId)
                .orElseThrow(AssessmentNotFoundException::new);
        return bills.findByAssessmentIdOrderByDueDateAscIdAsc(assessmentId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReserveInput> findReserve(Long assessmentId, Long userId) {
        assessments.findByIdAndUserId(assessmentId, userId)
                .orElseThrow(AssessmentNotFoundException::new);
        return reserves.findById(assessmentId).map(this::toDomain);
    }

    @Override
    @Transactional
    public ReserveInput saveReserve(ReserveInput reserve, Long userId) {
        assessments.findByIdAndUserIdForUpdate(reserve.getAssessmentId(), userId)
                .orElseThrow(AssessmentNotFoundException::new);
        return toDomain(reserves.saveAndFlush(new AssessmentReserveJpaEntity(reserve)));
    }

    private ReserveInput toDomain(AssessmentReserveJpaEntity entity) {
        return new ReserveInput(entity.getAssessmentId(), entity.getAvailableReserveAmount(),
                entity.getBalanceAsOfDate(), entity.getDataStatus());
    }

    private AssessmentBill toDomain(AssessmentBillJpaEntity entity) {
        return new AssessmentBill(entity.getSourceBillId(), entity.getBillName(), entity.getAmountDue(),
                entity.getDueDate(), entity.getPaymentStatus(), entity.getFullyPaidAt());
    }
}
