package com.fianceapp.api.scoringconfiguration.application.repository;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;

import java.util.List;
import java.util.Optional;

public interface ScoringModelVersionRepository {
    boolean existsByVersionCode(String versionCode);

    boolean existsByVersionCodeAndIdNot(String versionCode, Long id);

    ScoringModelVersion save(ScoringModelVersion version);

    Optional<ScoringModelVersion> findById(Long id);

    // Chỉ gọi trong transaction ghi để khóa bản ghi trước khi kiểm tra trạng thái và sửa.
    Optional<ScoringModelVersion> findByIdForUpdate(Long id);

    List<ScoringModelVersion> findAll();

    List<ScoringModelVersion> findByStatus(ScoringModelVersionStatus status);
}
