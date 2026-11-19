package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Getter
@Entity
@Table(name = "formula_definitions", uniqueConstraints =
        @UniqueConstraint(name = "uk_formula_code_version", columnNames = {"code", "version"}))
public class FormulaJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Column(name = "version", nullable = false, columnDefinition = "INT UNSIGNED")
    private Integer version;

    @Column(name = "expression", nullable = false, columnDefinition = "TEXT")
    private String expression;

    @Column(name = "implementation_key", nullable = false, length = 100)
    private String implementationKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "input_schema", nullable = false, columnDefinition = "JSON")
    private Map<String, Object> inputSchema;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    protected FormulaJpaEntity() {
    }

    public FormulaJpaEntity(Long id, String code, Integer version, String expression, String implementationKey,
                            Map<String, Object> inputSchema, String description) {
        this.id = id;
        this.code = code;
        this.version = version;
        this.expression = expression;
        this.implementationKey = implementationKey;
        this.inputSchema = inputSchema;
        this.description = description;
    }
}
