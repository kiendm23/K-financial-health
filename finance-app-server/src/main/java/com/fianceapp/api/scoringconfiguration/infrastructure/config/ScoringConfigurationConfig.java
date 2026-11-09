package com.fianceapp.api.scoringconfiguration.infrastructure.config;

import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.service.CriterionService;
import com.fianceapp.api.scoringconfiguration.application.usecase.CriterionUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScoringConfigurationConfig {

    @Bean
    public CriterionUseCase criterionUseCase(CriterionRepository criterionRepository) {
        return new CriterionService(criterionRepository);
    }
}
