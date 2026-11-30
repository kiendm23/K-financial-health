package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ModelCriterionJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataModelCriterionRepository extends JpaRepository<ModelCriterionJpaEntity, Long> {
    boolean existsByModelVersion_IdAndCriterion_Id(Long modelVersionId, Long criterionId);

    @EntityGraph(attributePaths = "criterion")
    List<ModelCriterionJpaEntity> findByModelVersion_IdOrderByIdAsc(Long modelVersionId);

    @EntityGraph(attributePaths = "criterion")
    Optional<ModelCriterionJpaEntity> findByIdAndModelVersion_Id(Long id, Long modelVersionId);

    // Đọc bảng đã có trong SQL nguồn mà chưa phải tạo trước module ModelIndicator.
    @Query(value = "select count(*) from model_indicators where model_criterion_id = :id", nativeQuery = true)
    long countIndicatorsByModelCriterionId(@Param("id") Long id);
}
