package com.fianceapp.api.assessmentscoring.infrastructure.config;

import com.fianceapp.api.assessmentscoring.application.gateway.AssessmentScoringModelGateway;
import com.fianceapp.api.assessmentscoring.application.gateway.AssessmentSnapshotGateway;
import com.fianceapp.api.assessmentscoring.application.repository.AssessmentScoreRepository;
import com.fianceapp.api.assessmentscoring.application.service.AssessmentScoringService;
import com.fianceapp.api.assessmentscoring.application.usecase.AssessmentScoringUseCase;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AssessmentScoringConfiguration {
    @Bean
    public AssessmentScoringUseCase assessmentScoringUseCase(FinancialAssessmentRepository assessments,
                                                            AssessmentSnapshotGateway snapshots,
                                                            AssessmentScoringModelGateway models,
                                                            AssessmentScoreRepository scores,
                                                            TransactionRunner transactions, Clock clock) {
        return new AssessmentScoringService(assessments, snapshots, models, scores, transactions, clock);
    }
}
