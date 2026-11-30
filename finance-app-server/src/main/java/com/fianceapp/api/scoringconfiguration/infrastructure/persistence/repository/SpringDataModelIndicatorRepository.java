package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ModelIndicatorJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataModelIndicatorRepository extends JpaRepository<ModelIndicatorJpaEntity, Long> {
    boolean existsByModelCriterion_IdAndIndicator_Id(Long modelCriterionId, Long indicatorId);

    @EntityGraph(attributePaths = {"modelCriterion.criterion", "indicator", "formula"})
    List<ModelIndicatorJpaEntity> findByModelCriterion_IdOrderByIdAsc(Long modelCriterionId);

    @EntityGraph(attributePaths = {"modelCriterion.criterion", "indicator", "formula"})
    Optional<ModelIndicatorJpaEntity> findByIdAndModelCriterion_Id(Long id, Long modelCriterionId);

    @Query(value = "select count(*) from indicator_results where model_indicator_id = :id", nativeQuery = true)
    long countResultsByModelIndicatorId(@Param("id") Long id);
}
