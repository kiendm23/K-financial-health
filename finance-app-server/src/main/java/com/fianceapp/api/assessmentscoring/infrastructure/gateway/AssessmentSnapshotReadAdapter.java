package com.fianceapp.api.assessmentscoring.infrastructure.gateway;

import com.fianceapp.api.assessmentscoring.application.gateway.AssessmentSnapshotGateway;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringInputs;
import com.fianceapp.api.financialassessment.application.usecase.AssessmentInputUseCase;
import org.springframework.stereotype.Component;

@Component
public class AssessmentSnapshotReadAdapter implements AssessmentSnapshotGateway {
    private final AssessmentInputUseCase assessments;

    public AssessmentSnapshotReadAdapter(AssessmentInputUseCase assessments) {
        this.assessments = assessments;
    }

    @Override
    public ScoringInputs getCapturedInputs(Long userId, Long assessmentId) {
        var captured = assessments.getCapturedInputs(userId, assessmentId);
        var snapshot = captured.snapshot();
        var assessment = snapshot.assessment();
        var months = snapshot.monthlyInputs().stream()
                .map(month -> new ScoringInputs.Month(month.monthStart(), month.incomeAmount(),
                        month.expenseAmount(), month.essentialExpenseAmount()))
                .toList();
        var bills = snapshot.bills().stream()
                .map(bill -> new ScoringInputs.Bill(bill.sourceBillId(), bill.dueDate(),
                        bill.paymentStatus(), bill.fullyPaidAt()))
                .toList();
        var reserve = snapshot.reserve();

        return new ScoringInputs(assessment.id(), captured.modelVersionId(), assessment.periodStart(),
                assessment.periodEnd(), assessment.dataCutoffAt(), months, reserve.availableReserveAmount(),
                reserve.balanceAsOfDate(), bills);
    }
}
