package com.cekdulu.adapter.ai;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.exception.AiServiceException;

public class AiResponseParser {
    private final ObjectMapper objectMapper;

    public AiResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public HasilPemeriksaan parse(String response) {
        try {
            String json = response == null ? "" : response.trim();
            if (json.startsWith("```")) {
                json = json.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "");
            }
            JsonNode root = objectMapper.readTree(json);
            double score = root.path("riskScore").asDouble(Double.NaN);
            if (score > 1 && score <= 100) {
                score /= 100;
            }
            return new HasilPemeriksaan(
                    score,
                    stringList(root.path("indicators")),
                    root.path("summary").asText(""),
                    stringList(root.path("safeSteps")),
                    stringList(root.path("extracted")));
        } catch (com.fasterxml.jackson.core.JsonProcessingException | IllegalArgumentException exception) {
            throw new AiServiceException("Jawaban AI tidak dapat dibaca sebagai hasil analisis");
        }
    }

    private List<String> stringList(JsonNode node) {
        List<String> values = new ArrayList<>();
        if (node.isArray()) {
            node.forEach(value -> {
                if (value.isTextual() && !value.asText().isBlank()) {
                    values.add(value.asText().trim());
                }
            });
        }
        return values;
    }
}
