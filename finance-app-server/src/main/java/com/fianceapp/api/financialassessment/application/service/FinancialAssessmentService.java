package com.fianceapp.api.financialassessment.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentUnavailableException;
import com.fianceapp.api.financialassessment.application.gateway.ScoringModelGateway;
import com.fianceapp.api.financialassessment.application.model.AssessmentPageResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentResponse;
import com.fianceapp.api.financialassessment.application.model.CreateAssessmentRequest;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import com.fianceapp.api.financialassessment.application.usecase.FinancialAssessmentUseCase;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class FinancialAssessmentService implements FinancialAssessmentUseCase {
    private final FinancialAssessmentRepository assessments;
    private final ScoringModelGateway scoringModels;
    private final TransactionRunner transactions;
    private final Clock clock;

    public FinancialAssessmentService(FinancialAssessmentRepository assessments, ScoringModelGateway scoringModels,
                                      TransactionRunner transactions, Clock clock) {
        this.assessments = assessments;
        this.scoringModels = scoringModels;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public AssessmentResponse create(CreateAssessmentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu tạo kỳ đánh giá không được để trống");
        }
        FinancialAssessment.validatePeriod(request.periodStart(), request.periodEnd());
        return transactions.required(() -> {
            Long versionId = scoringModels.findApplicableVersionId()
                    .orElseThrow(AssessmentUnavailableException::new);
            FinancialAssessment assessment = new FinancialAssessment(
                    request.userId(), versionId, request.periodStart(), request.periodEnd(),
                    LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS));
            return AssessmentResponse.from(assessments.save(assessment));
        });
    }

    @Override
    public AssessmentPageResponse getAssessments(Long userId, AssessmentStatus status, int page, int size) {
        requireUserId(userId);
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("page phải từ 0, size từ 1 đến 100 và vị trí trang không vượt giới hạn hỗ trợ");
        }
        var result = assessments.findByUserId(userId, status, page, size);
        return AssessmentPageResponse.from(result, page, size);
    }

    @Override
    public AssessmentResponse getById(Long userId, Long assessmentId) {
        requireUserId(userId);
        if (assessmentId == null || assessmentId <= 0) {
            throw new IllegalArgumentException("ID kỳ đánh giá phải lớn hơn 0");
        }
        return assessments.findByIdAndUserId(assessmentId, userId)
                .map(AssessmentResponse::from)
                .orElseThrow(AssessmentNotFoundException::new);
    }

    private static void requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
    }
}
