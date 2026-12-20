package com.fianceapp.api.financialassessment.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.exception.AssessmentInputsChangedException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentInputsNotCapturedException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotEditableException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import com.fianceapp.api.financialassessment.application.exception.InvalidAssessmentInputsException;
import com.fianceapp.api.financialassessment.application.gateway.FinancialDataGateway;
import com.fianceapp.api.financialassessment.application.model.AssessmentInputsResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentSnapshotResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentValidationResponse;
import com.fianceapp.api.financialassessment.application.model.BillSummary;
import com.fianceapp.api.financialassessment.application.model.CapturedAssessmentInputs;
import com.fianceapp.api.financialassessment.application.model.CaptureInputsRequest;
import com.fianceapp.api.financialassessment.application.model.ConfirmMonthRequest;
import com.fianceapp.api.financialassessment.application.model.InputValidationError;
import com.fianceapp.api.financialassessment.application.model.ReserveResponse;
import com.fianceapp.api.financialassessment.application.model.SaveReserveRequest;
import com.fianceapp.api.financialassessment.application.repository.AssessmentInputRepository;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import com.fianceapp.api.financialassessment.application.usecase.AssessmentInputUseCase;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;
import com.fianceapp.api.financialassessment.domain.model.MonthlyInput;
import com.fianceapp.api.financialassessment.domain.model.ReserveDataStatus;
import com.fianceapp.api.financialassessment.domain.model.ReserveInput;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;

public class AssessmentInputService implements AssessmentInputUseCase {
    private final FinancialAssessmentRepository assessments;
    private final AssessmentInputRepository inputs;
    private final TransactionRunner transactions;
    private final FinancialDataGateway financialData;
    private final Clock clock;

    public AssessmentInputService(FinancialAssessmentRepository assessments, AssessmentInputRepository inputs,
                                  TransactionRunner transactions, FinancialDataGateway financialData, Clock clock) {
        this.assessments = assessments;
        this.inputs = inputs;
        this.transactions = transactions;
        this.financialData = financialData;
        this.clock = clock;
    }

    @Override
    public AssessmentInputsResponse getInputs(Long userId, Long assessmentId) {
        requireValidIds(userId, assessmentId);
        return transactions.required(() -> {
            var assessment = assessments.findByIdAndUserId(assessmentId, userId)
                    .orElseThrow(AssessmentNotFoundException::new);

            requireEditableAssessment(assessment);
            var cutoff = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
            return readCurrentInputs(assessment, cutoff);
        });
    }

    private AssessmentInputsResponse readCurrentInputs(FinancialAssessment assessment, LocalDateTime cutoff) {
        Long userId = assessment.getUserId();
        Long assessmentId = assessment.getId();
        var summaries = financialData.getMonthlySummaries(userId, assessment.getPeriodStart(),
                assessment.getPeriodEnd(), cutoff);
        var confirmed = inputs.findConfirmedMonths(assessmentId);
        var months = summaries.stream()
                .map(row -> AssessmentInputsResponse.Month.from(row, confirmed.get(row.monthStart())))
                .toList();
        var reserve = getReserve(userId, assessmentId);
        var bills = financialData.getDueBills(userId, assessment.getPeriodStart(), assessment.getPeriodEnd(), cutoff);
        String revision = InputRevision.calculate(assessment, months, reserve, bills);
        var validation = AssessmentInputValidator.validate(months, reserve, bills, cutoff.toLocalDate());
        return new AssessmentInputsResponse(AssessmentResponse.from(assessment), months, reserve,
                bills, revision, validation);
    }

    @Override
    public AssessmentValidationResponse validateInputs(Long userId, Long assessmentId) {
        return getInputs(userId, assessmentId).validation();
    }

    @Override
    public AssessmentSnapshotResponse captureInputs(CaptureInputsRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Yêu cầu chốt dữ liệu không được để trống");
        }
        requireValidIds(request.userId(), request.assessmentId());
        return transactions.required(() -> {
            var assessment = lockAssessment(request.assessmentId(), request.userId());
            if (inputs.hasCapturedInputs(assessment.getId())) {
                return readCapturedInputs(assessment);
            }
            if (assessment.getStatus() != AssessmentStatus.PENDING) {
                throw new AssessmentNotEditableException();
            }

            var cutoff = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
            var current = readCurrentInputs(assessment, cutoff);
            if (!current.inputRevision().equals(request.inputRevision())) {
                throw new AssessmentInputsChangedException();
            }
            requireCapturableInputs(current.validation(), request.confirmBillsComplete());

            var capturedBills = current.bills().stream()
                    .filter(bill -> !bill.dueDate().isAfter(cutoff.toLocalDate()))
                    .map(BillSummary::toAssessmentBill)
                    .toList();
            inputs.saveCapturedBills(assessment.getId(), capturedBills);
            var capturedAssessment = assessments.save(assessment.withDataCutoffAt(cutoff));
            return readCapturedInputs(capturedAssessment);
        });
    }

    @Override
    public AssessmentSnapshotResponse getInputSnapshot(Long userId, Long assessmentId) {
        return getCapturedInputs(userId, assessmentId).snapshot();
    }

    @Override
    public CapturedAssessmentInputs getCapturedInputs(Long userId, Long assessmentId) {
        requireValidIds(userId, assessmentId);
        return transactions.required(() -> {
            var captured = assessments.findCapturedByIdAndUserId(assessmentId, userId);
            if (captured.isPresent()) {
                var assessment = captured.get();
                return new CapturedAssessmentInputs(assessment.getModelVersionId(), readCapturedInputs(assessment));
            }

            assessments.findByIdAndUserId(assessmentId, userId).orElseThrow(AssessmentNotFoundException::new);
            throw new AssessmentInputsNotCapturedException();
        });
    }

    private void requireCapturableInputs(AssessmentValidationResponse validation, boolean confirmBillsComplete) {
        var errors = new ArrayList<>(validation.errors());
        if (!confirmBillsComplete) {
            errors.add(new InputValidationError("confirmBillsComplete", "confirmBillsComplete", null, null,
                    "Hãy xác nhận đã khai báo đủ hóa đơn trong kỳ."));
        }
        if (!errors.isEmpty()) {
            throw new InvalidAssessmentInputsException(errors);
        }
    }

    private AssessmentSnapshotResponse readCapturedInputs(FinancialAssessment assessment) {
        Long assessmentId = assessment.getId();
        Long userId = assessment.getUserId();
        var months = inputs.findConfirmedMonths(assessmentId).values().stream()
                .sorted(Comparator.comparing(MonthlyInput::monthStart))
                .map(month -> new AssessmentInputsResponse.Month(month.monthStart(), month.incomeAmount(),
                        month.expenseAmount(), month.essentialExpenseAmount(), 0, month.confirmed()))
                .toList();
        var reserve = getReserve(userId, assessmentId);
        var bills = inputs.findCapturedBills(assessmentId, userId);
        var summary = new AssessmentSnapshotResponse.Assessment(assessmentId, assessment.getPeriodStart(),
                assessment.getPeriodEnd(), assessment.getStatus(), assessment.getDataCutoffAt(),
                assessment.getTotalScore());
        return new AssessmentSnapshotResponse(summary, months, reserve, bills);
    }

    @Override
    public ReserveResponse getReserve(Long userId, Long assessmentId) {
        requireValidIds(userId, assessmentId);
        return inputs.findReserve(assessmentId, userId)
                .map(ReserveResponse::from)
                .orElseGet(() -> ReserveResponse.unknown(assessmentId));
    }

    @Override
    public ReserveResponse saveReserve(SaveReserveRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu quỹ dự phòng không được để trống");
        }
        requireValidIds(request.userId(), request.assessmentId());
        return transactions.required(() -> {
            lockEditableAssessment(request.assessmentId(), request.userId());
            ReserveInput reserve = new ReserveInput(request.assessmentId(), request.availableReserveAmount(),
                    request.balanceAsOfDate(), ReserveDataStatus.CONFIRMED);
            return ReserveResponse.from(inputs.saveReserve(reserve, request.userId()));
        });
    }

    @Override
    public void confirmMonth(ConfirmMonthRequest request) {
        requireValidIds(request.userId(), request.assessmentId());
        transactions.required(() -> {
            var assessment = lockEditableAssessment(request.assessmentId(), request.userId());
            LocalDate month = request.monthStart();
            if (month == null || month.getDayOfMonth() != 1
                    || month.isBefore(assessment.getPeriodStart().withDayOfMonth(1))
                    || month.isAfter(assessment.getPeriodEnd())) {
                throw new IllegalArgumentException("monthStart phải là ngày đầu của một tháng thuộc kỳ đánh giá");
            }
            if (request.confirmed()) {
                confirmCurrentTotals(request, assessment);
            } else {
                inputs.unconfirmMonth(assessment.getId(), month);
            }
            return null;
        });
    }

    private void confirmCurrentTotals(ConfirmMonthRequest request, FinancialAssessment assessment) {
        if (request.incomeAmount() == null || request.expenseAmount() == null) {
            throw new IllegalArgumentException("Cần gửi tổng thu và tổng chi đã xem để xác nhận tháng");
        }
        LocalDate month = request.monthStart();
        LocalDate lastDay = month.withDayOfMonth(month.lengthOfMonth());
        LocalDate from = month.isBefore(assessment.getPeriodStart()) ? assessment.getPeriodStart() : month;
        LocalDate to = lastDay.isAfter(assessment.getPeriodEnd()) ? assessment.getPeriodEnd() : lastDay;
        var cutoff = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        var current = financialData.getMonthlySummaries(request.userId(), from, to, cutoff).getFirst();
        var confirmed = new MonthlyInput(month, current.incomeAmount(), current.expenseAmount(),
                current.essentialExpenseAmount(), true);
        if (!confirmed.confirms(request.incomeAmount(), request.expenseAmount(), request.essentialExpenseAmount())) {
            throw new AssessmentInputsChangedException();
        }
        inputs.saveConfirmedMonth(assessment.getId(), confirmed);
    }

    private FinancialAssessment lockEditableAssessment(Long assessmentId, Long userId) {
        var assessment = lockAssessment(assessmentId, userId);
        requireEditableAssessment(assessment);
        return assessment;
    }

    private FinancialAssessment lockAssessment(Long assessmentId, Long userId) {
        return assessments.findByIdAndUserIdForUpdate(assessmentId, userId)
                .orElseThrow(AssessmentNotFoundException::new);
    }

    private void requireEditableAssessment(FinancialAssessment assessment) {
        if (assessment.getStatus() != AssessmentStatus.PENDING || inputs.hasCapturedInputs(assessment.getId())) {
            throw new AssessmentNotEditableException();
        }
    }

    private static void requireValidIds(Long userId, Long assessmentId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
        if (assessmentId == null || assessmentId <= 0) {
            throw new IllegalArgumentException("ID kỳ đánh giá phải lớn hơn 0");
        }
    }
}
