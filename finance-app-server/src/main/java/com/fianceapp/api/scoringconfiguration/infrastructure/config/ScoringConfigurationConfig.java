package com.fianceapp.api.scoringconfiguration.infrastructure.config;

import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.FormulaRepository;
import com.fianceapp.api.scoringconfiguration.application.repository.IndicatorRepository;
import com.fianceapp.api.scoringconfiguration.application.service.CriterionService;
import com.fianceapp.api.scoringconfiguration.application.service.FormulaService;
import com.fianceapp.api.scoringconfiguration.application.service.IndicatorService;
import com.fianceapp.api.scoringconfiguration.application.usecase.CriterionUseCase;
import com.fianceapp.api.scoringconfiguration.application.usecase.FormulaUseCase;
import com.fianceapp.api.scoringconfiguration.application.usecase.IndicatorUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
                                            CriterionRepository criterionRepository) {
        return new IndicatorService(indicatorRepository, criterionRepository);
    }
}
