package com.fianceapp.api.airecommendation.infrastructure.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fianceapp.api.airecommendation.application.exception.AiRecommendationException;
import com.fianceapp.api.airecommendation.application.gateway.RecommendationGateway;
import com.fianceapp.api.airecommendation.application.model.RecommendationTopic;
import com.fianceapp.api.airecommendation.domain.model.RecommendationSuggestion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.fianceapp.api.airecommendation.application.exception.AiRecommendationException.Reason.RECOMMENDATION_INVALID_RESPONSE;
import static com.fianceapp.api.airecommendation.application.exception.AiRecommendationException.Reason.RECOMMENDATION_UNAVAILABLE;

public class GeminiRecommendationAdapter implements RecommendationGateway {
    private static final Logger LOG = LoggerFactory.getLogger(GeminiRecommendationAdapter.class);
    private static final String INTERACTIONS_URL = "https://generativelanguage.googleapis.com/v1beta/interactions";
    private static final String API_REVISION = "2026-05-20";
    private static final String PROMPT_VERSION = "uc11-v2";

    private static final String PROMPT = """
            Viết nội dung cho các thẻ “Gợi ý cải thiện” của Finance App bằng tiếng Việt tự nhiên.
            Các chủ đề theo thứ tự ưu tiên:
            %s

            Viết đúng một gợi ý cho mỗi mã chủ đề. Trong JSON, trường topic giữ nguyên mã, trường
            reason nói ngắn gọn lợi ích của việc làm, trường action là một bước cụ thể để người đọc
            tự thực hiện. Viết action thành một hoặc hai câu ngắn, mở đầu bằng động từ và chỉ rõ
            cần xem khoản nào hoặc thực hiện thao tác nào. Mỗi thẻ phải có một việc khác nhau.

            Chỉ sử dụng các chủ đề được cung cấp. Tuyệt đối không khẳng định người dùng có khoản dư,
            đang trả trễ, hay có giao dịch cụ thể. Có thể diễn đạt theo điều kiện, chẳng hạn
            “nếu còn dư”. Không tự đặt số tiền, tỷ lệ, số tháng dự phòng hay thời hạn. Không đưa
            lời khuyên đầu tư, vay vốn hoặc yêu cầu sửa dữ liệu và cấu hình hệ thống.

            Trả một đối tượng JSON có trường suggestions chứa toàn bộ gợi ý, không kèm Markdown.
            """;

    private final RestClient client;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String model;

    public GeminiRecommendationAdapter(RestClient client, ObjectMapper mapper, String apiKey, String model) {
        this.client = client;
        this.mapper = mapper;
        this.apiKey = apiKey.strip();
        this.model = model.strip();
    }

    @Override
    public String modelName() {
        return model;
    }

    @Override
    public String promptVersion() {
        return PROMPT_VERSION;
    }

    @Override
    public List<RecommendationSuggestion> generate(List<RecommendationTopic> topics) {
        if (apiKey.isEmpty()) {
            LOG.warn("Gemini API key is missing");
            throw new AiRecommendationException(RECOMMENDATION_UNAVAILABLE);
        }

        String topicLines = topics.stream()
                .map(topic -> "%s: %s".formatted(topic.name(), topic.description()))
                .collect(Collectors.joining("\n"));
        var body = Map.of("model", model, "input", PROMPT.formatted(topicLines),
                "store", false, "response_format", responseFormat(topics));
        JsonNode response;
        try {
            response = client.post()
                    .uri(INTERACTIONS_URL)
                    .header("x-goog-api-key", apiKey)
                    .header("Api-Revision", API_REVISION)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException exception) {
            LOG.warn("Gemini interactions returned HTTP {}", exception.getStatusCode().value());
            throw new AiRecommendationException(RECOMMENDATION_UNAVAILABLE);
        } catch (RestClientException exception) {
            LOG.warn("Gemini interactions could not be read ({})", exception.getClass().getSimpleName());
            throw new AiRecommendationException(RECOMMENDATION_UNAVAILABLE);
        }
        return readSuggestions(response, topics);
    }

    private static Map<String, Object> responseFormat(List<RecommendationTopic> topics) {
        var item = Map.of("type", "object", "properties", Map.of(
                        "topic", Map.of("type", "string", "enum", topics.stream().map(Enum::name).toList()),
                        "reason", Map.of("type", "string"),
                        "action", Map.of("type", "string")),
                "required", List.of("topic", "reason", "action"));
        var array = Map.of("type", "array", "items", item, "minItems", topics.size(), "maxItems", topics.size());
        var schema = Map.of("type", "object", "properties", Map.of("suggestions", array),
                "required", List.of("suggestions"));
        return Map.of("type", "text", "mime_type", "application/json", "schema", schema);
    }

    private List<RecommendationSuggestion> readSuggestions(JsonNode response, List<RecommendationTopic> topics) {
        if (response == null || !"completed".equals(response.path("status").asText())
                || !response.path("steps").isArray()) {
            throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
        }

        JsonNode output = null;
        for (JsonNode step : response.path("steps")) {
            if ("model_output".equals(step.path("type").asText())) {
                output = step;
            }
        }
        if (output == null || !output.path("content").isArray()) {
            throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
        }

        var json = new StringBuilder();
        for (JsonNode content : output.path("content")) {
            if ("text".equals(content.path("type").asText()) && content.path("text").isTextual()) {
                json.append(content.path("text").textValue());
            }
        }
        try {
            var result = mapper.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readTree(json.toString());
            if (result == null || !result.isObject() || result.size() != 1) {
                throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
            }
            var suggestions = result.path("suggestions");
            if (!suggestions.isArray() || suggestions.size() != topics.size()) {
                throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
            }

            var byTopic = new EnumMap<RecommendationTopic, RecommendationSuggestion>(RecommendationTopic.class);
            for (JsonNode item : suggestions) {
                String code = requireText(item, "topic", 50);
                var topic = topics.stream().filter(candidate -> candidate.name().equals(code)).findFirst()
                        .orElseThrow(() -> new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE));
                if (item.size() != 3 || byTopic.containsKey(topic)) {
                    throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
                }
                byTopic.put(topic, new RecommendationSuggestion(topic.title(),
                        requireText(item, "reason", 360), requireText(item, "action", 420)));
            }
            return topics.stream().map(byTopic::get).toList();
        } catch (JsonProcessingException exception) {
            throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
        }
    }

    private static String requireText(JsonNode suggestion, String field, int maxLength) {
        var value = suggestion.path(field);
        if (!value.isTextual() || value.textValue().isBlank() || value.textValue().length() > maxLength) {
            throw new AiRecommendationException(RECOMMENDATION_INVALID_RESPONSE);
        }
        return value.textValue().strip();
    }
}
