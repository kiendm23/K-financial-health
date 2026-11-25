package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionCodeAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotEditableException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringModelVersionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelVersionResponse;
import com.fianceapp.api.scoringconfiguration.application.model.UpdateScoringModelVersionRequest;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelVersionRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.ScoringModelVersionUseCase;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersion;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public class ScoringModelVersionService implements ScoringModelVersionUseCase {
    private final ScoringModelVersionRepository versions;
    private final TransactionRunner transactions;
    private final Clock clock;

    public ScoringModelVersionService(ScoringModelVersionRepository versions,
                                      TransactionRunner transactions, Clock clock) {
        this.versions = Objects.requireNonNull(versions, "ScoringModelVersionRepository không được null");
        this.transactions = Objects.requireNonNull(transactions, "TransactionRunner không được null");
        this.clock = Objects.requireNonNull(clock, "Clock không được null");
    }

    @Override
    public ScoringModelVersionResponse create(CreateScoringModelVersionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu phiên bản mô hình không được null");
        }
        ScoringModelVersion version = new ScoringModelVersion(request.getVersionCode(), request.getName(),
                request.getDescription(), LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS));
        return transactions.required(() -> {
            if (versions.existsByVersionCode(version.getVersionCode())) {
                throw new ScoringModelVersionCodeAlreadyExistsException(version.getVersionCode());
            }
            return ScoringModelVersionResponse.from(versions.save(version));
        });
    }

    @Override
    public ScoringModelVersionResponse getById(Long id) {
        requireValidId(id);
        return versions.findById(id).map(ScoringModelVersionResponse::from)
                .orElseThrow(() -> new ScoringModelVersionNotFoundException(id));
    }

    @Override
    public List<ScoringModelVersionResponse> getVersions(ScoringModelVersionStatus status) {
        List<ScoringModelVersion> result = status == null ? versions.findAll() : versions.findByStatus(status);
        return result.stream().map(ScoringModelVersionResponse::from).toList();
    }

    @Override
    public ScoringModelVersionResponse update(UpdateScoringModelVersionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu sửa phiên bản mô hình không được null");
        }
        requireValidId(request.getId());
        return transactions.required(() -> {
            ScoringModelVersion current = versions.findByIdForUpdate(request.getId())
                    .orElseThrow(() -> new ScoringModelVersionNotFoundException(request.getId()));
            if (current.getStatus() != ScoringModelVersionStatus.DRAFT) {
                throw new ScoringModelVersionNotEditableException(current.getId());
            }

            ScoringModelVersion updated = new ScoringModelVersion(
                    current.getId(),
                    request.getVersionCode() != null ? request.getVersionCode() : current.getVersionCode(),
                    request.getName() != null ? request.getName() : current.getName(),
                    current.getStatus(),
                    request.getDescription() != null ? request.getDescription() : current.getDescription(),
                    current.getCreatedAt(),
                    current.getPublishedAt()
            );
            if (versions.existsByVersionCodeAndIdNot(updated.getVersionCode(), updated.getId())) {
                throw new ScoringModelVersionCodeAlreadyExistsException(updated.getVersionCode());
            }
            return ScoringModelVersionResponse.from(versions.save(updated));
        });
    }

    private static void requireValidId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }
    }
}
