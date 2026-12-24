package com.fianceapp.api.airecommendation.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fianceapp.api.airecommendation.application.repository.AiRecommendationRepository;
import com.fianceapp.api.airecommendation.domain.model.AiRecommendation;
import com.fianceapp.api.airecommendation.domain.model.AiRecommendationStatus;
import com.fianceapp.api.airecommendation.domain.model.RecommendationSuggestion;
import com.fianceapp.api.airecommendation.infrastructure.persistence.entity.AiRecommendationJpaEntity;
import com.fianceapp.api.airecommendation.infrastructure.persistence.repository.SpringDataAiRecommendationRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class AiRecommendationPersistenceAdapter implements AiRecommendationRepository {
    private final SpringDataAiRecommendationRepository repository;
    private final ObjectMapper mapper;

    public AiRecommendationPersistenceAdapter(SpringDataAiRecommendationRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public AiRecommendation save(AiRecommendation recommendation) {
        var row = recommendation.id() == null
                ? new AiRecommendationJpaEntity(recommendation.assessmentId(), recommendation.modelName(),
                        recommendation.promptVersion(), recommendation.createdAt())
                : repository.findByIdAndAssessmentId(recommendation.id(), recommendation.assessmentId())
                        .orElseThrow(() -> new IllegalStateException("Không tìm thấy bản ghi gợi ý trong kỳ đánh giá"));
        row.updateResult(recommendation.status(), writeSuggestions(recommendation.suggestions()),
                recommendation.completedAt());
        return toDomain(repository.saveAndFlush(row));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AiRecommendation> findLatestCompletedByAssessmentId(long assessmentId) {
        return repository.findFirstByAssessmentIdAndStatusOrderByCreatedAtDescIdDesc(
                        assessmentId, AiRecommendationStatus.COMPLETED)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AiRecommendation> findLatestProcessingByAssessmentId(long assessmentId) {
        return repository.findFirstByAssessmentIdAndStatusOrderByCreatedAtDescIdDesc(
                        assessmentId, AiRecommendationStatus.PROCESSING)
                .map(this::toDomain);
    }

    private String writeSuggestions(List<RecommendationSuggestion> suggestions) {
        if (suggestions.isEmpty()) {
            return null;
        }
        try {
            return mapper.writeValueAsString(suggestions);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Không thể mã hóa nội dung gợi ý", exception);
        }
    }

    private AiRecommendation toDomain(AiRecommendationJpaEntity row) {
        try {
            List<RecommendationSuggestion> suggestions = row.getRecommendationText() == null
                    ? List.of()
                    : mapper.readValue(row.getRecommendationText(), new TypeReference<>() {});
            return new AiRecommendation(row.getId(), row.getAssessmentId(), row.getModelName(),
                    row.getPromptVersion(), row.getStatus(), suggestions, row.getCreatedAt(), row.getCompletedAt());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Không thể đọc nội dung gợi ý đã lưu", exception);
        }
    }
}
