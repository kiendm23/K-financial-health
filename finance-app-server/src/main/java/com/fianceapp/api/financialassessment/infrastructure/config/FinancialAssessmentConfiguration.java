package com.fianceapp.api.financialassessment.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.gateway.FinancialDataGateway;
import com.fianceapp.api.financialassessment.application.gateway.ScoringModelGateway;
import com.fianceapp.api.financialassessment.application.repository.AssessmentInputRepository;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import com.fianceapp.api.financialassessment.application.service.AssessmentInputService;
import com.fianceapp.api.financialassessment.application.service.FinancialAssessmentService;
import com.fianceapp.api.financialassessment.application.usecase.AssessmentInputUseCase;
import com.fianceapp.api.financialassessment.application.usecase.FinancialAssessmentUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class FinancialAssessmentConfiguration {
    @Bean
    public AssessmentInputUseCase assessmentInputUseCase(FinancialAssessmentRepository assessments,
                                                       AssessmentInputRepository inputs,
                                                       TransactionRunner transactions,
                                                       FinancialDataGateway financialData, Clock clock) {
        return new AssessmentInputService(assessments, inputs, transactions, financialData, clock);
    }

    @Bean
    public FinancialAssessmentUseCase financialAssessmentUseCase(FinancialAssessmentRepository assessments,
                                                                  ScoringModelGateway scoringModels,
                                                                  TransactionRunner transactions, Clock clock) {
        return new FinancialAssessmentService(assessments, scoringModels, transactions, clock);
    }
}
