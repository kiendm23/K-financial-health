package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelConfigurationRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ScoringModelConfigurationReadAdapter implements ScoringModelConfigurationRepository {
    private static final String USED_RULES = """
            select scoring_rule_id from model_criteria where model_version_id = :versionId
            union
            select mi.scoring_rule_id from model_indicators mi
            join model_criteria mc on mc.id = mi.model_criterion_id where mc.model_version_id = :versionId
            """;
    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public ScoringModelConfigurationReadAdapter(DataSource dataSource, ObjectMapper mapper) {
        this.jdbc = new NamedParameterJdbcTemplate(dataSource);
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<ScoringModelConfiguration> findByVersionId(Long modelVersionId) {
        Map<String, Object> arguments = Map.of("versionId", modelVersionId);
        List<Version> versions = jdbc.query("""
                select id, version_code, name, status, description, created_at, published_at
                from scoring_model_versions where id = :versionId
                """, arguments, (rs, row) -> new Version(id(rs, "id"), rs.getString("version_code"),
                rs.getString("name"), rs.getString("status"), rs.getString("description"),
                time(rs, "created_at"), time(rs, "published_at")));
        if (versions.isEmpty()) {
            return Optional.empty();
        }

        Map<Long, List<IndicatorSelection>> indicators = new LinkedHashMap<>();
        jdbc.query("""
                select mi.id, mi.model_criterion_id, mi.indicator_id, mi.formula_id, mi.scoring_rule_id,
                       mi.formula_parameters, i.id as definition_id, i.criterion_id as indicator_criterion_id,
                       i.code as indicator_code, i.name as indicator_name, i.unit, i.value_type,
                       i.measurement_role, i.description as indicator_description,
                       f.id as formula_definition_id, f.code as formula_code, f.version as formula_version,
                       f.expression, f.implementation_key, f.input_schema, f.description as formula_description
                from model_indicators mi join model_criteria mc on mc.id = mi.model_criterion_id
                left join indicator_definitions i on i.id = mi.indicator_id
                left join formula_definitions f on f.id = mi.formula_id
                where mc.model_version_id = :versionId order by mi.model_criterion_id, mi.id
                """, arguments, rs -> {
            Long parentId = id(rs, "model_criterion_id");
            IndicatorDefinition indicator = id(rs, "definition_id") == null ? null : new IndicatorDefinition(
                    id(rs, "definition_id"), id(rs, "indicator_criterion_id"), rs.getString("indicator_code"),
                    rs.getString("indicator_name"), rs.getString("unit"), rs.getString("value_type"),
                    rs.getString("measurement_role"), rs.getString("indicator_description"));
            Number formulaVersion = (Number) rs.getObject("formula_version");
            FormulaDefinition formula = id(rs, "formula_definition_id") == null ? null : new FormulaDefinition(
                    id(rs, "formula_definition_id"), rs.getString("formula_code"),
                    formulaVersion == null ? null : formulaVersion.intValue(), rs.getString("expression"),
                    rs.getString("implementation_key"), json(rs.getString("input_schema")), rs.getString("formula_description"));
            indicators.computeIfAbsent(parentId, ignored -> new ArrayList<>()).add(new IndicatorSelection(
                    id(rs, "id"), parentId, id(rs, "indicator_id"), indicator, id(rs, "formula_id"), formula,
                    id(rs, "scoring_rule_id"), json(rs.getString("formula_parameters"))));
        });

        List<CriterionSelection> criteria = jdbc.query("""
                select mc.id, mc.model_version_id, mc.criterion_id, mc.weight, mc.scoring_rule_id,
                       c.id as definition_id, c.code, c.name, c.status, c.description
                from model_criteria mc left join criteria c on c.id = mc.criterion_id
                where mc.model_version_id = :versionId order by mc.id
                """, arguments, (rs, row) -> new CriterionSelection(id(rs, "id"), id(rs, "model_version_id"),
                id(rs, "criterion_id"), id(rs, "definition_id") == null ? null : new CriterionDefinition(
                id(rs, "definition_id"), rs.getString("code"), rs.getString("name"), rs.getString("status"),
                rs.getString("description")), rs.getBigDecimal("weight"), id(rs, "scoring_rule_id"),
                indicators.getOrDefault(id(rs, "id"), List.of())));

        Map<Long, List<Point>> points = new LinkedHashMap<>();
        jdbc.query("select id, scoring_rule_id, input_value, score_value from scoring_rule_points "
                        + "where scoring_rule_id in (" + USED_RULES + ") order by scoring_rule_id, input_value, id",
                arguments, rs -> {
                    points.computeIfAbsent(id(rs, "scoring_rule_id"), ignored -> new ArrayList<>())
                            .add(new Point(id(rs, "id"), rs.getBigDecimal("input_value"), rs.getBigDecimal("score_value")));
                });
        Map<Long, RuleDefinition> rules = new LinkedHashMap<>();
        jdbc.query("select id, code, version, rule_type, implementation_key, parameters, description "
                        + "from scoring_rules where id in (" + USED_RULES + ") order by id", arguments, rs -> {
            Long ruleId = id(rs, "id");
            Number version = (Number) rs.getObject("version");
            rules.put(ruleId, new RuleDefinition(ruleId, rs.getString("code"), version == null ? null : version.intValue(),
                    rs.getString("rule_type"), rs.getString("implementation_key"), json(rs.getString("parameters")),
                    rs.getString("description"), points.getOrDefault(ruleId, List.of())));
        });
        return Optional.of(new ScoringModelConfiguration(versions.getFirst(), criteria, rules));
    }

    private Object json(String value) {
        if (value == null) {
            return null;
        }
        try {
            return mapper.readerFor(Object.class).with(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).readValue(value);
        } catch (JsonProcessingException exception) {
            // Giá trị sai sẽ được validation báo tại trường cần sửa, không làm hỏng toàn bộ báo cáo.
            return value;
        }
    }

    private static Long id(ResultSet rs, String column) throws SQLException {
        Number value = (Number) rs.getObject(column);
        return value == null ? null : value.longValue();
    }

    private static LocalDateTime time(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
