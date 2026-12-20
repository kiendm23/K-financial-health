package com.fianceapp.api.assessmentscoring.application.service;

import com.fianceapp.api.assessmentscoring.application.exception.AssessmentScoreNotFoundException;
import com.fianceapp.api.assessmentscoring.application.exception.AssessmentScoringDataException;
import com.fianceapp.api.assessmentscoring.application.gateway.AssessmentScoringModelGateway;
import com.fianceapp.api.assessmentscoring.application.gateway.AssessmentSnapshotGateway;
import com.fianceapp.api.assessmentscoring.application.model.AssessmentScoringResult;
import com.fianceapp.api.assessmentscoring.application.repository.AssessmentScoreRepository;
import com.fianceapp.api.assessmentscoring.application.usecase.AssessmentScoringUseCase;
import com.fianceapp.api.assessmentscoring.domain.model.AssessmentScore;
import com.fianceapp.api.assessmentscoring.domain.service.AssessmentScoreCalculator;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotEditableException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class AssessmentScoringService implements AssessmentScoringUseCase {
    private final FinancialAssessmentRepository assessments;
    private final AssessmentSnapshotGateway snapshots;
    private final AssessmentScoringModelGateway models;
    private final AssessmentScoreRepository scores;
    private final TransactionRunner transactions;
    private final Clock clock;

    public AssessmentScoringService(FinancialAssessmentRepository assessments, AssessmentSnapshotGateway snapshots,
                                    AssessmentScoringModelGateway models, AssessmentScoreRepository scores,
                                    TransactionRunner transactions, Clock clock) {
        this.assessments = assessments;
        this.snapshots = snapshots;
        this.models = models;
        this.scores = scores;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public AssessmentScoringResult score(Long userId, Long assessmentId) {
        requireValidIds(userId, assessmentId);
        return transactions.required(() -> {
            var assessment = assessments.findByIdAndUserIdForUpdate(assessmentId, userId)
                    .orElseThrow(AssessmentNotFoundException::new);
            if (assessment.getStatus() == AssessmentStatus.COMPLETED) {
                return readResult(assessment);
            }
            if (assessment.getStatus() != AssessmentStatus.PENDING) {
                throw new AssessmentNotEditableException();
            }

            var inputs = snapshots.getCapturedInputs(userId, assessmentId);
            var configuration = models.getConfiguration(assessment.getModelVersionId());
            AssessmentScore score;
            try {
                score = AssessmentScoreCalculator.calculate(inputs, configuration);
            } catch (IllegalArgumentException exception) {
                throw new AssessmentScoringDataException(exception);
            }

            var scoredAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
            scores.save(score, scoredAt);
            var completed = assessments.save(assessment.completeScoring(score.totalScore(), scoredAt));
            return readResult(completed);
        });
    }

    @Override
    public AssessmentScoringResult getResult(Long userId, Long assessmentId) {
        requireValidIds(userId, assessmentId);
        return transactions.required(() -> {
            var assessment = assessments.findByIdAndUserId(assessmentId, userId)
                    .orElseThrow(AssessmentNotFoundException::new);
            return readResult(assessment);
        });
    }

    private AssessmentScoringResult readResult(FinancialAssessment assessment) {
        if (assessment.getStatus() != AssessmentStatus.COMPLETED || assessment.getTotalScore() == null) {
            throw new AssessmentScoreNotFoundException();
        }
        var criteria = scores.findByAssessmentId(assessment.getId());
        if (criteria.isEmpty()) {
            throw new AssessmentScoreNotFoundException();
        }
        return new AssessmentScoringResult(assessment.getId(), assessment.getCompletedAt(), assessment.getTotalScore(),
                criteria);
    }

    private static void requireValidIds(Long userId, Long assessmentId) {
        if (userId == null || userId <= 0 || assessmentId == null || assessmentId <= 0) {
            throw new IllegalArgumentException("ID người dùng và ID kỳ đánh giá phải lớn hơn 0");
        }
    }
}
