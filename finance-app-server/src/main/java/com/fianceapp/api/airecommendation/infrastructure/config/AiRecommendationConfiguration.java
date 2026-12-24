package com.fianceapp.api.airecommendation.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fianceapp.api.airecommendation.application.gateway.RecommendationContextGateway;
import com.fianceapp.api.airecommendation.application.gateway.RecommendationGateway;
import com.fianceapp.api.airecommendation.application.repository.AiRecommendationRepository;
import com.fianceapp.api.airecommendation.application.service.AiRecommendationService;
import com.fianceapp.api.airecommendation.application.usecase.AiRecommendationUseCase;
import com.fianceapp.api.airecommendation.infrastructure.gateway.GeminiRecommendationAdapter;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class AiRecommendationConfiguration {
    @Bean
    public RecommendationGateway geminiRecommendationGateway(RestClient.Builder builder, ObjectMapper mapper,
            @Value("${GEMINI_API_KEY:}") String apiKey,
            @Value("${GEMINI_MODEL:gemini-3.5-flash-lite}") String model) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(12));
        var client = builder.requestFactory(factory).build();
        return new GeminiRecommendationAdapter(client, mapper, apiKey, model);
    }

    @Bean
    public AiRecommendationUseCase aiRecommendationUseCase(RecommendationContextGateway contexts,
            RecommendationGateway generator, AiRecommendationRepository recommendations,
            FinancialAssessmentRepository assessments, TransactionRunner transactions, Clock clock) {
        return new AiRecommendationService(contexts, generator, recommendations, assessments, transactions, clock);
    }
}
