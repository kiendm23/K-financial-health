package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(name = "criteria")
public class CriterionJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private ActivationStatus status;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    protected CriterionJpaEntity() {
    }

    public CriterionJpaEntity(String code, String name, ActivationStatus status, String description) {
        this.code = code;
        this.name = name;
        this.status = status;
        this.description = description;
    }
}
