package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity.ScoringModelVersionJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataScoringModelVersionRepository extends JpaRepository<ScoringModelVersionJpaEntity, Long> {
    Optional<ScoringModelVersionJpaEntity> findFirstByStatusOrderByPublishedAtDescIdDesc(ScoringModelVersionStatus status);

    boolean existsByVersionCode(String versionCode);

    boolean existsByVersionCodeAndIdNot(String versionCode, Long id);

    List<ScoringModelVersionJpaEntity> findAllByOrderByCreatedAtDescIdDesc();

    List<ScoringModelVersionJpaEntity> findByStatusOrderByCreatedAtDescIdDesc(ScoringModelVersionStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ScoringModelVersionJpaEntity v where v.id = :id")
    Optional<ScoringModelVersionJpaEntity> findByIdForUpdate(@Param("id") Long id);
}
