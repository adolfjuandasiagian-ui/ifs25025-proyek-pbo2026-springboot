package com.cekdulu.adapter.ai;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.cekdulu.domain.exception.AiServiceException;
import com.cekdulu.domain.repository.IAiClient;

public class OpenAiCompatibleClient implements IAiClient {
    private final RestClient restClient;
    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper;

    public OpenAiCompatibleClient(
            RestClient.Builder builder,
            String endpoint,
            String apiKey,
            String model,
            int timeoutSeconds,
            ObjectMapper objectMapper) {
        this(createRestClient(builder, timeoutSeconds), endpoint, apiKey, model, objectMapper);
    }

    OpenAiCompatibleClient(
            RestClient restClient,
            String endpoint,
            String apiKey,
            String model,
            ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.objectMapper = objectMapper;
    }

    private static RestClient createRestClient(RestClient.Builder builder, int timeoutSeconds) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
        return builder.requestFactory(requestFactory).build();
    }

    @Override
    public String generate(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiServiceException("OPENAI_KEY belum dikonfigurasi");
        }
        try {
            String rawResponse = restClient.post()
                    .uri(endpoint)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(Map.of(
                            "model", model,
                            "messages", List.of(Map.of("role", "user", "content", prompt)),
                            "temperature", 0.1))
                    .retrieve()
                    .body(String.class);
            JsonNode response = rawResponse == null ? null : objectMapper.readTree(rawResponse);
            JsonNode content = response == null
                    ? null
                    : response.path("choices").path(0).path("message").path("content");
            if (content == null || !content.isTextual() || content.asText().isBlank()) {
                throw new AiServiceException("Respons OpenAI-compatible tidak berisi teks");
            }
            return content.asText();
        } catch (RestClientException | JsonProcessingException exception) {
            throw new AiServiceException("Layanan OpenAI-compatible sedang tidak dapat dihubungi");
        }
    }
}
