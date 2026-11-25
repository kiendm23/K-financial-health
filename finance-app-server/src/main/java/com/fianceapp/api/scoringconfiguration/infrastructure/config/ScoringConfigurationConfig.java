package com.fianceapp.api.scoringconfiguration.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.FormulaRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.IndicatorRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelVersionRepository;
import com.fianceapp.api.scoringconfiguration.application.service.CriterionService;
import com.fianceapp.api.scoringconfiguration.application.service.FormulaService;
import com.fianceapp.api.scoringconfiguration.application.service.IndicatorService;
import com.fianceapp.api.scoringconfiguration.application.service.ScoringModelVersionService;
import com.fianceapp.api.scoringconfiguration.application.usecase.CriterionUseCase;
import com.fianceapp.api.scoringconfiguration.application.usecase.FormulaUseCase;
import com.fianceapp.api.scoringconfiguration.application.usecase.IndicatorUseCase;
import com.fianceapp.api.scoringconfiguration.application.usecase.ScoringModelVersionUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ScoringConfigurationConfig {

    @Bean
    public CriterionUseCase criterionUseCase(CriterionRepository criterionRepository) {
        return new CriterionService(criterionRepository);
    }

    @Bean
    public FormulaUseCase formulaUseCase(FormulaRepository formulaRepository) {
        return new FormulaService(formulaRepository);
    }

    @Bean
    public IndicatorUseCase indicatorUseCase(IndicatorRepository indicatorRepository,
                                            CriterionRepository criterionRepository,
                                            TransactionRunner transactions) {
        return new IndicatorService(indicatorRepository, criterionRepository, transactions);
    }

    @Bean
    public ScoringModelVersionUseCase scoringModelVersionUseCase(ScoringModelVersionRepository versions,
                                                                TransactionRunner transactions, Clock clock) {
        return new ScoringModelVersionService(versions, transactions, clock);
    }
}
