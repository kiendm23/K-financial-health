package com.fianceapp.api.scoringconfiguration.domain.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** Kiểm tra bộ cấu hình nghiên cứu; không thực thi công thức hoặc tính điểm người dùng. */
public final class ScoringModelConfigurationValidator {
    private static final List<String> REQUIRED_CRITERIA = List.of("C1", "C2", "C3", "C4");

    private ScoringModelConfigurationValidator() { }

    public record Result(BigDecimal totalWeight, List<ConfigurationValidationError> errors) {
        public Result {
            errors = List.copyOf(errors);
        }

        public boolean valid() {
            return errors.isEmpty();
        }
    }

    public static Result validate(ScoringModelConfiguration configuration) {
        return new Validation(configuration, true).run();
    }

    public static Result validateForScoring(ScoringModelConfiguration configuration) {
        return new Validation(configuration, false).run();
    }

    private record IndicatorProfile(String code, FormulaImplementationKey formula, String unit,
                                    BigDecimal upper, boolean increasing) { }

    private static List<IndicatorProfile> indicators(String criterion) {
        return switch (criterion) {
            case "C1" -> List.of(new IndicatorProfile("SR", FormulaImplementationKey.SAVING_RATE_V1, "PERCENT", new BigDecimal("20"), true),
                    new IndicatorProfile("DR", FormulaImplementationKey.DEFICIT_MONTH_RATE_V1, "PERCENT", new BigDecimal("100"), false));
            case "C2" -> List.of(new IndicatorProfile("RM", FormulaImplementationKey.RESERVE_MONTHS_V1, "MONTH", new BigDecimal("6"), true));
            case "C3" -> List.of(new IndicatorProfile("OTR", FormulaImplementationKey.ON_TIME_PAYMENT_RATE_V1, "PERCENT", new BigDecimal("100"), true));
            case "C4" -> List.of(new IndicatorProfile("CVI", FormulaImplementationKey.INCOME_VARIATION_COEFFICIENT_V1, "PERCENT", new BigDecimal("100"), false));
            default -> List.of();
        };
    }

    private record Scope(String path, Long modelCriterionId, String criterionCode,
                         Long modelIndicatorId, String indicatorCode) {
        Scope child(String path, Long id, String code) {
            return new Scope(path, modelCriterionId, criterionCode, id, code);
        }
    }

    private static final class Validation {
        private final ScoringModelConfiguration configuration;
        private final boolean requireActiveCriteria;
        private final List<ConfigurationValidationError> errors = new ArrayList<>();
        private BigDecimal totalWeight = BigDecimal.ZERO;

        Validation(ScoringModelConfiguration configuration, boolean requireActiveCriteria) {
            this.configuration = Objects.requireNonNull(configuration);
            this.requireActiveCriteria = requireActiveCriteria;
        }

        Result run() {
            Scope root = new Scope("", null, null, null, null);
            validateVersion(root);
            Set<String> selected = new HashSet<>();
            for (int i = 0; i < configuration.criteria().size(); i++) {
                CriterionSelection row = configuration.criteria().get(i);
                String code = row.criterion() == null ? "" : normalize(row.criterion().code());
                Scope scope = new Scope("criteria[" + i + "]", row.id(), code.isEmpty() ? null : code, null, null);
                if (!code.isEmpty() && !selected.add(code)) {
                    error(scope, "DUPLICATE_CRITERION", "code", "Tiêu chí " + code + " được chọn nhiều lần", "Mỗi mã một lần", code);
                }
                validateCriterion(row, scope);
            }
            for (String code : REQUIRED_CRITERIA) {
                if (!selected.contains(code)) {
                    error(new Scope("", null, code, null, null), "MISSING_CRITERION", "criteria",
                            "Phiên bản chưa chọn tiêu chí " + code, code, null);
                }
            }
            if (totalWeight.compareTo(BigDecimal.ONE) != 0) {
                error(root, "INVALID_TOTAL_WEIGHT", "totalWeight", "Tổng trọng số AHP phải bằng 1, hiện tại là "
                        + totalWeight.toPlainString(), BigDecimal.ONE, totalWeight);
            }
            return new Result(totalWeight, errors);
        }

        private void validateVersion(Scope scope) {
            Version version = configuration.version();
            id(scope, "id", version.id());
            text(scope, "versionCode", version.versionCode(), 30);
            text(scope, "name", version.name(), 255);
            if (text(scope, "status", version.status(), 20)) {
                expect(scope, "INVALID_VERSION_STATUS", "status", "Trạng thái phiên bản không được hỗ trợ",
                        List.of("DRAFT", "PUBLISHED", "RETIRED"), version.status(),
                        Set.of("DRAFT", "PUBLISHED", "RETIRED").contains(version.status()));
            }
            if (version.createdAt() == null) {
                missing(scope, "createdAt", "Thời điểm tạo phiên bản không được null", "Thời điểm tạo");
            }
            if ("PUBLISHED".equals(version.status()) && version.publishedAt() == null) {
                missing(scope, "publishedAt", "Phiên bản PUBLISHED thiếu thời điểm công bố", "Thời điểm công bố");
            }
            if ("DRAFT".equals(version.status()) && version.publishedAt() != null) {
                error(scope, "INVALID_PUBLISHED_AT", "publishedAt", "Phiên bản DRAFT phải có publishedAt=null", null, version.publishedAt().toString());
            }
        }

        private void validateCriterion(CriterionSelection row, Scope scope) {
            id(scope, "modelCriterionId", row.id());
            id(scope, "criterionId", row.criterionId());
            if (!Objects.equals(configuration.version().id(), row.modelVersionId())) {
                error(scope, "INVALID_CRITERION_SCOPE", "modelVersionId", "Cấu hình tiêu chí thuộc sai phiên bản",
                        configuration.version().id(), row.modelVersionId());
            }
            if (row.weight() == null) {
                missing(scope, "weight", "Tiêu chí " + scope.criterionCode() + " chưa có trọng số AHP (weight=null)", "0 < weight <= 1");
            } else {
                totalWeight = totalWeight.add(row.weight());
                if (row.weight().compareTo(BigDecimal.ZERO) <= 0 || row.weight().compareTo(BigDecimal.ONE) > 0
                        || row.weight().stripTrailingZeros().scale() > 10) {
                    error(scope, "INVALID_WEIGHT", "weight", "Trọng số phải >0, <=1, tối đa 10 chữ số thập phân có nghĩa",
                            "0 < weight <= 1", row.weight());
                }
            }
            CriterionDefinition criterion = row.criterion();
            boolean metadataValid = false;
            if (criterion == null) {
                error(scope, "CRITERION_NOT_FOUND", "criterionId", "Không tìm thấy tiêu chí danh mục được tham chiếu", "ID tiêu chí tồn tại", row.criterionId());
            } else {
                int before = errors.size();
                id(scope, "criterionId", criterion.id());
                text(scope, "code", criterion.code(), 20);
                text(scope, "name", criterion.name(), 255);
                if (text(scope, "status", criterion.status(), 20) && requireActiveCriteria
                        && !"ACTIVE".equals(criterion.status())) {
                    error(scope, "CRITERION_NOT_ACTIVE", "status", "Tiêu chí " + scope.criterionCode() + " phải đang ACTIVE", "ACTIVE", criterion.status());
                }
                metadataValid = errors.size() == before;
            }
            String code = scope.criterionCode() == null ? "" : scope.criterionCode();
            if (!code.isEmpty() && !REQUIRED_CRITERIA.contains(code)) {
                error(scope, "UNSUPPORTED_CRITERION", "code", "Chưa có hợp đồng nghiên cứu cho tiêu chí " + code, REQUIRED_CRITERIA, code);
            }
            ScoringRule rule = validateRule(row.scoringRuleId(), scope, "scoringRule", "Tiêu chí " + code);
            if (rule != null && metadataValid && REQUIRED_CRITERIA.contains(code)) {
                ScoringRuleType expected = "C1".equals(code) ? ScoringRuleType.WEIGHTED_MEAN : ScoringRuleType.SINGLE_INDICATOR;
                if (rule.getRuleType() != expected) {
                    error(scope, "INVALID_CRITERION_RULE_TYPE", "scoringRule.ruleType", "Rule tạo điểm không phù hợp tiêu chí " + code,
                            expected.name(), rule.getRuleType().name());
                } else {
                    try {
                        CriterionScoringRulePolicy.requireCompatible(new Criterion(criterion.id(), criterion.code(), criterion.name(),
                                ActivationStatus.ACTIVE, criterion.description()), rule);
                    } catch (IllegalArgumentException exception) {
                        error(scope, "INVALID_CRITERION_RULE_PARAMETERS", "scoringRule.parameters", exception.getMessage(),
                                "C1: SR=0.5, DR=0.5; C2: RM; C3: OTR; C4: CVI", rule.getParameters());
                    }
                }
            }
            Set<String> selected = new HashSet<>();
            List<IndicatorProfile> expected = indicators(code);
            for (int i = 0; i < row.indicators().size(); i++) {
                IndicatorSelection indicator = row.indicators().get(i);
                String indicatorCode = indicator.indicator() == null ? "" : normalize(indicator.indicator().code());
                Scope child = scope.child(scope.path() + ".indicators[" + i + "]", indicator.id(), indicatorCode.isEmpty() ? null : indicatorCode);
                if (!indicatorCode.isEmpty() && !selected.add(indicatorCode)) {
                    error(child, "DUPLICATE_INDICATOR", "code", "Đặc trưng " + indicatorCode + " được chọn nhiều lần", "Mỗi mã một lần", indicatorCode);
                }
                IndicatorProfile profile = expected.stream().filter(value -> value.code().equals(indicatorCode)).findFirst().orElse(null);
                validateIndicator(row, indicator, child, profile);
            }
            for (IndicatorProfile profile : expected) {
                if (!selected.contains(profile.code())) {
                    error(scope.child(scope.path(), null, profile.code()), "MISSING_INDICATOR", "indicators",
                            "Tiêu chí " + code + " chưa chọn đặc trưng " + profile.code(), profile.code(), null);
                }
            }
        }

        private void validateIndicator(CriterionSelection parent, IndicatorSelection row, Scope scope, IndicatorProfile profile) {
            id(scope, "modelIndicatorId", row.id());
            id(scope, "indicatorId", row.indicatorId());
            if (!Objects.equals(parent.id(), row.modelCriterionId())) {
                error(scope, "INVALID_INDICATOR_SCOPE", "modelCriterionId", "Đặc trưng thuộc sai cấu hình tiêu chí", parent.id(), row.modelCriterionId());
            }
            IndicatorDefinition indicator = row.indicator();
            if (indicator == null) {
                error(scope, "INDICATOR_NOT_FOUND", "indicatorId", "Không tìm thấy đặc trưng danh mục được tham chiếu", "ID đặc trưng tồn tại", row.indicatorId());
            } else {
                text(scope, "code", indicator.code(), 50);
                text(scope, "name", indicator.name(), 255);
                text(scope, "unit", indicator.unit(), 30);
                if (!Objects.equals(parent.criterionId(), indicator.criterionId())) {
                    error(scope, "INDICATOR_WRONG_CRITERION", "indicatorId", "Đặc trưng danh mục không thuộc tiêu chí đang cấu hình",
                            parent.criterionId(), indicator.criterionId());
                }
                if (indicator.valueType() == null) {
                    missing(scope, "valueType", "Kiểu giá trị đặc trưng đang null", "NUMERIC");
                } else {
                    expect(scope, "INVALID_VALUE_TYPE", "valueType", "Đặc trưng nghiên cứu phải có kiểu NUMERIC", "NUMERIC",
                            indicator.valueType(), "NUMERIC".equals(indicator.valueType()));
                }
                if (text(scope, "measurementRole", indicator.measurementRole(), 30)) {
                    expect(scope, "INVALID_MEASUREMENT_ROLE", "measurementRole", "Vai trò đo lường không được hỗ trợ",
                            List.of("PRIMARY", "INTERMEDIATE", "SUPPLEMENTARY"), indicator.measurementRole(),
                            Set.of("PRIMARY", "INTERMEDIATE", "SUPPLEMENTARY").contains(indicator.measurementRole()));
                }
                if (profile == null && !normalize(indicator.code()).isEmpty()) {
                    error(scope, "UNEXPECTED_INDICATOR", "code", "Đặc trưng không nằm trong bộ nghiên cứu của tiêu chí " + scope.criterionCode(),
                            indicators(scope.criterionCode() == null ? "" : scope.criterionCode()).stream().map(IndicatorProfile::code).toList(), indicator.code());
                }
                if (profile != null && indicator.unit() != null) {
                    boolean compatible = profile.unit().equalsIgnoreCase(indicator.unit().strip())
                            || "PERCENT".equals(profile.unit()) && "%".equals(indicator.unit().strip());
                    expect(scope, "INVALID_INDICATOR_UNIT", "unit", "Đơn vị không phù hợp đặc trưng " + profile.code(), profile.unit(), indicator.unit(), compatible);
                }
            }
            validateFormula(row, scope, profile);
            if (row.formulaParameters() != null && (!(row.formulaParameters() instanceof Map<?, ?> parameters) || !parameters.isEmpty())) {
                error(scope, "INVALID_FORMULA_PARAMETERS", "formulaParameters", "Các công thức hiện tại chỉ nhận formulaParameters=null hoặc {}",
                        "null hoặc {}", row.formulaParameters());
            }
            ScoringRule rule = validateRule(row.scoringRuleId(), scope, "scoringRule", "Đặc trưng " + scope.indicatorCode());
            if (rule != null && rule.getRuleType() != ScoringRuleType.LINEAR_INTERPOLATION) {
                error(scope, "INVALID_INDICATOR_RULE_TYPE", "scoringRule.ruleType", "Đặc trưng phải dùng quy tắc nội suy", "LINEAR_INTERPOLATION", rule.getRuleType().name());
            } else if (rule != null && profile != null) {
                List<ScoringRulePoint> points = rule.getPoints();
                if (points.size() != 2) {
                    error(scope, "INVALID_RESEARCH_ANCHORS", "scoringRule.points", "Rule " + profile.code() + " phải có đúng hai mốc theo nghiên cứu", 2, points.size());
                } else {
                    BigDecimal lowScore = profile.increasing() ? BigDecimal.ZERO : new BigDecimal("100");
                    BigDecimal highScore = profile.increasing() ? new BigDecimal("100") : BigDecimal.ZERO;
                    anchor(scope, "scoringRule.points[0].inputValue", BigDecimal.ZERO, points.get(0).getInputValue());
                    anchor(scope, "scoringRule.points[0].scoreValue", lowScore, points.get(0).getScoreValue());
                    anchor(scope, "scoringRule.points[1].inputValue", profile.upper(), points.get(1).getInputValue());
                    anchor(scope, "scoringRule.points[1].scoreValue", highScore, points.get(1).getScoreValue());
                }
            }
        }

        private void validateFormula(IndicatorSelection row, Scope scope, IndicatorProfile profile) {
            if (!id(scope, "formulaId", row.formulaId())) {
                return;
            }
            FormulaDefinition formula = row.formula();
            if (formula == null) {
                error(scope, "FORMULA_NOT_FOUND", "formulaId", "Không tìm thấy công thức được tham chiếu", "ID công thức tồn tại", row.formulaId());
                return;
            }
            int before = errors.size();
            text(scope, "formula.code", formula.code(), 100);
            version(scope, "formula.version", formula.version());
            text(scope, "formula.expression", formula.expression(), null);
            if (text(scope, "formula.implementationKey", formula.implementationKey(), 100)) {
                try {
                    FormulaImplementationKey.requireKnown(formula.implementationKey());
                } catch (IllegalArgumentException exception) {
                    error(scope, "UNSUPPORTED_FORMULA", "formula.implementationKey", exception.getMessage(), "Bộ xử lý công thức được hỗ trợ", formula.implementationKey());
                }
                if (profile != null) {
                    expect(scope, "FORMULA_NOT_COMPATIBLE", "formula.implementationKey", "Công thức không phù hợp đặc trưng " + profile.code(),
                            profile.formula().name(), formula.implementationKey(), profile.formula().name().equals(formula.implementationKey()));
                }
            }
            if (formula.inputSchema() == null) {
                missing(scope, "formula.inputSchema", "Công thức thiếu inputSchema", "JSON object mô tả đầu vào");
            } else if (!(formula.inputSchema() instanceof Map<?, ?>)) {
                error(scope, "INVALID_FORMULA_SCHEMA", "formula.inputSchema", "inputSchema phải là JSON object", "JSON object", formula.inputSchema());
            }
            if (errors.size() == before) {
                try {
                    new Formula(formula.id(), formula.code(), formula.version(), formula.expression(), formula.implementationKey(), object(formula.inputSchema()), formula.description());
                } catch (IllegalArgumentException exception) {
                    error(scope, "INVALID_FORMULA_SCHEMA", "formula.inputSchema", exception.getMessage(), "Schema object/properties/required hợp lệ", formula.inputSchema());
                }
            }
        }

        private ScoringRule validateRule(Long ruleId, Scope scope, String prefix, String owner) {
            if (ruleId == null) {
                missing(scope, "scoringRuleId", owner + " chưa chọn quy tắc (scoringRuleId=null)", "ID quy tắc phù hợp");
                return null;
            }
            if (!id(scope, "scoringRuleId", ruleId)) {
                return null;
            }
            RuleDefinition rule = configuration.rules().get(ruleId);
            if (rule == null) {
                error(scope, "SCORING_RULE_NOT_FOUND", "scoringRuleId", owner + " tham chiếu rule không tồn tại", "ID quy tắc tồn tại", ruleId);
                return null;
            }
            int before = errors.size();
            text(scope, prefix + ".code", rule.code(), 100);
            version(scope, prefix + ".version", rule.version());
            ScoringRuleType type = null;
            if (text(scope, prefix + ".ruleType", rule.ruleType(), 40)) {
                try {
                    type = ScoringRuleType.valueOf(rule.ruleType());
                } catch (IllegalArgumentException exception) {
                    error(scope, "UNSUPPORTED_RULE_TYPE", prefix + ".ruleType", "Loại quy tắc chưa được hỗ trợ", List.of("LINEAR_INTERPOLATION", "WEIGHTED_MEAN", "SINGLE_INDICATOR"), rule.ruleType());
                }
            }
            if (text(scope, prefix + ".implementationKey", rule.implementationKey(), 100) && type != null) {
                try {
                    ScoringRuleImplementationKey.requireCompatible(type, rule.implementationKey().strip());
                } catch (IllegalArgumentException exception) {
                    error(scope, "INVALID_RULE_IMPLEMENTATION", prefix + ".implementationKey", exception.getMessage(), "Bộ xử lý khớp ruleType", rule.implementationKey());
                }
            }
            validateRuleParameters(rule, type, scope, prefix);
            List<ScoringRulePoint> points = new ArrayList<>();
            if (type == ScoringRuleType.LINEAR_INTERPOLATION && rule.points().size() < 2) {
                error(scope, "MISSING_RULE_POINTS", prefix + ".points", "Quy tắc nội suy thiếu ít nhất hai điểm neo", ">= 2 điểm", rule.points().size());
            }
            if (type != null && type != ScoringRuleType.LINEAR_INTERPOLATION && !rule.points().isEmpty()) {
                error(scope, "INVALID_RULE_POINTS", prefix + ".points", "Rule tiêu chí không được có điểm neo", List.of(), rule.points());
            }
            Set<BigDecimal> inputs = new TreeSet<>();
            for (int i = 0; i < rule.points().size(); i++) {
                Point point = rule.points().get(i);
                String path = prefix + ".points[" + i + "]";
                int pointBefore = errors.size();
                id(scope, path + ".id", point.id());
                decimalPoint(scope, path + ".inputValue", point.inputValue(), true);
                decimalPoint(scope, path + ".scoreValue", point.scoreValue(), false);
                if (point.inputValue() != null && !inputs.add(point.inputValue())) {
                    error(scope, "DUPLICATE_ANCHOR_INPUT", path + ".inputValue", "Giá trị đầu vào của điểm neo bị trùng", "Giá trị không trùng", point.inputValue());
                }
                if (pointBefore == errors.size()) {
                    points.add(new ScoringRulePoint(point.id(), point.inputValue(), point.scoreValue()));
                }
            }
            if (before != errors.size() || type == null) {
                return null;
            }
            try {
                return new ScoringRule(rule.id(), rule.code(), rule.version(), type, rule.implementationKey(),
                        rule.parameters() == null ? null : object(rule.parameters()), rule.description(), points);
            } catch (IllegalArgumentException exception) {
                error(scope, "INVALID_RULE_PARAMETERS", prefix + ".parameters", exception.getMessage(), "Tham số đúng hợp đồng bộ xử lý", rule.parameters());
                return null;
            }
        }

        private void validateRuleParameters(RuleDefinition rule, ScoringRuleType type, Scope scope, String prefix) {
            if (type == null) {
                return;
            }
            String field = prefix + ".parameters";
            if (type == ScoringRuleType.LINEAR_INTERPOLATION) {
                if (rule.parameters() != null && !(rule.parameters() instanceof Map<?, ?>)) {
                    error(scope, "INVALID_RULE_PARAMETERS", field, "parameters nội suy phải là null hoặc JSON object rỗng", "null hoặc {}", rule.parameters());
                }
                return;
            }
            if (rule.parameters() == null) {
                missing(scope, field, "Rule tạo điểm tiêu chí thiếu parameters", "JSON object theo loại rule");
            } else if (!(rule.parameters() instanceof Map<?, ?> parameters)) {
                error(scope, "INVALID_RULE_PARAMETERS", field, "parameters phải là JSON object", "JSON object", rule.parameters());
            } else if (type == ScoringRuleType.SINGLE_INDICATOR) {
                Object code = parameters.get("indicatorCode");
                if (code == null) {
                    missing(scope, field + ".indicatorCode", "Rule lấy điểm thiếu parameters.indicatorCode", "Mã đặc trưng");
                } else if (!(code instanceof String text) || text.isBlank()) {
                    error(scope, "INVALID_RULE_PARAMETER", field + ".indicatorCode", "indicatorCode phải là mã đặc trưng không rỗng", "Mã đặc trưng", code);
                }
            } else {
                Object weights = parameters.get("weights");
                if (weights == null) {
                    missing(scope, field + ".weights", "Rule kết hợp thiếu parameters.weights", "Object mã/tỷ lệ kết hợp");
                } else if (!(weights instanceof Map<?, ?> values)) {
                    error(scope, "INVALID_RULE_PARAMETER", field + ".weights", "weights phải là JSON object", "Object mã/tỷ lệ", weights);
                } else {
                    for (var entry : values.entrySet()) {
                        String weightField = field + ".weights." + entry.getKey();
                        if (entry.getValue() == null) {
                            missing(scope, weightField, "Tỷ lệ kết hợp của " + entry.getKey() + " đang null", "0 < tỷ lệ <= 1");
                        } else if (!(entry.getValue() instanceof Number)) {
                            error(scope, "INVALID_RULE_PARAMETER", weightField, "Tỷ lệ kết hợp phải là số JSON", "Số JSON", entry.getValue());
                        }
                    }
                }
            }
        }

        private void decimalPoint(Scope scope, String field, BigDecimal value, boolean input) {
            if (value == null) {
                missing(scope, field, "Điểm neo thiếu " + (input ? "inputValue" : "scoreValue"), input ? "DECIMAL(30,10)" : "Điểm trong [0,100]");
                return;
            }
            try {
                new ScoringRulePoint(input ? value : BigDecimal.ZERO, input ? BigDecimal.ZERO : value);
            } catch (IllegalArgumentException exception) {
                error(scope, "INVALID_ANCHOR_VALUE", field, exception.getMessage(), input ? "DECIMAL(30,10)" : "Điểm trong [0,100], tối đa 4 chữ số thập phân có nghĩa", value);
            }
        }

        private void anchor(Scope scope, String field, BigDecimal expected, BigDecimal actual) {
            if (expected.compareTo(actual) != 0) {
                error(scope, "INVALID_RESEARCH_ANCHOR", field, "Mốc quy đổi " + scope.indicatorCode() + " không đúng nghiên cứu", expected, actual);
            }
        }

        private boolean id(Scope scope, String field, Long value) {
            if (value == null) {
                missing(scope, field, "Trường " + field + " đang null", "ID dương");
                return false;
            }
            if (value <= 0) {
                error(scope, "INVALID_ID", field, "Trường " + field + " phải lớn hơn 0", "> 0", value);
                return false;
            }
            return true;
        }

        private boolean text(Scope scope, String field, String value, Integer max) {
            if (value == null) {
                missing(scope, field, "Trường " + field + " đang null", "Chuỗi không rỗng");
                return false;
            }
            if (value.isBlank() || max != null && value.codePointCount(0, value.length()) > max) {
                error(scope, "INVALID_TEXT", field, "Trường " + field + " rỗng hoặc vượt độ dài cho phép", max == null ? "Chuỗi không rỗng" : "1–" + max + " ký tự", value);
                return false;
            }
            return true;
        }

        private void version(Scope scope, String field, Integer value) {
            if (value == null) {
                missing(scope, field, "Trường " + field + " đang null", ">= 1");
            } else if (value < 1) {
                error(scope, "INVALID_VERSION", field, "Phiên bản phải >=1", ">= 1", value);
            }
        }

        private void expect(Scope scope, String code, String field, String message, Object expected, Object actual, boolean valid) {
            if (!valid) {
                error(scope, code, field, message, expected, actual);
            }
        }

        private void missing(Scope scope, String field, String message, Object expected) {
            error(scope, "MISSING_FIELD", field, message, expected, null);
        }

        private void error(Scope scope, String code, String field, String message, Object expected, Object actual) {
            errors.add(new ConfigurationValidationError(code, message, scope.path().isEmpty() ? field : scope.path() + "." + field,
                    field, scope.modelCriterionId(), scope.criterionCode(), scope.modelIndicatorId(), scope.indicatorCode(), expected, actual));
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.strip().toUpperCase(Locale.ROOT);
    }

    private static Map<String, Object> object(Object value) {
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        ((Map<?, ?>) value).forEach((key, item) -> result.put(String.valueOf(key), item));
        return result;
    }
}
