package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity;

import com.fianceapp.api.scoringconfiguration.domain.model.IndicatorValueType;
import com.fianceapp.api.scoringconfiguration.domain.model.MeasurementRole;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(name = "indicator_definitions",
        uniqueConstraints = @UniqueConstraint(name = "uk_indicator_definitions_criterion_code",
                columnNames = {"criterion_id", "code"}),
        indexes = @Index(name = "idx_indicator_definitions_criterion_id", columnList = "criterion_id"))
public class IndicatorJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criterion_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_indicator_definitions_criterion"))
    private CriterionJpaEntity criterion;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit;

    // Lưu tên enum bằng VARCHAR theo thiết kế cấu hình MySQL.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "value_type", nullable = false, length = 20)
    private IndicatorValueType valueType;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "measurement_role", nullable = false, length = 30)
    private MeasurementRole measurementRole;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    protected IndicatorJpaEntity() {
    }

    public IndicatorJpaEntity(Long id, CriterionJpaEntity criterion, String code, String name, String unit,
                              IndicatorValueType valueType, MeasurementRole measurementRole, String description) {
        this.id = id;
        this.criterion = criterion;
        this.code = code;
        this.name = name;
        this.unit = unit;
        this.valueType = valueType;
        this.measurementRole = measurementRole;
        this.description = description;
    }
}
