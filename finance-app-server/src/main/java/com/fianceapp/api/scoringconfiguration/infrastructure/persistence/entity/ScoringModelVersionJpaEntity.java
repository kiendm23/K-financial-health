package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "scoring_model_versions", uniqueConstraints =
        @UniqueConstraint(name = "uk_scoring_model_version_code", columnNames = "version_code"))
public class ScoringModelVersionJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_code", nullable = false, length = 30)
    private String versionCode;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private ScoringModelVersionStatus status;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @Column(name = "published_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime publishedAt;

    protected ScoringModelVersionJpaEntity() {
    }

    public ScoringModelVersionJpaEntity(Long id, String versionCode, String name, ScoringModelVersionStatus status,
                                        String description, LocalDateTime createdAt, LocalDateTime publishedAt) {
        this.id = id;
        this.versionCode = versionCode;
        this.name = name;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
        this.publishedAt = publishedAt;
    }
}
