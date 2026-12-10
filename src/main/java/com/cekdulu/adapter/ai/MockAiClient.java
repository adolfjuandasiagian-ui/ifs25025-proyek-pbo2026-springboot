package com.cekdulu.adapter.ai;

import java.util.List;
import java.util.Locale;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cekdulu.domain.repository.IAiClient;

public class MockAiClient implements IAiClient {
    private final ObjectMapper objectMapper;

    public MockAiClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String generate(String prompt) {
        if (prompt.startsWith("Jelaskan hasil pemeriksaan")) {
            return "Jangan mengambil tindakan terburu-buru. Verifikasi informasi melalui kanal resmi.";
        }
        String input = extractInput(prompt).toLowerCase(Locale.ROOT);
        boolean suspicious = List.of("otp", "transfer", "hadiah", "apk", "segera klik", "pinjaman")
                .stream().anyMatch(input::contains);
        try {
            return objectMapper.writeValueAsString(java.util.Map.of(
                    "riskScore", suspicious ? 0.72 : 0.08,
                    "indicators", suspicious
                            ? List.of("Terdapat bahasa atau permintaan yang umum ditemukan pada penipuan")
                            : List.of(),
                    "summary", suspicious
                            ? "Input mengandung tanda yang perlu diwaspadai."
                            : "Tidak ditemukan tanda kuat dalam analisis mock.",
                    "safeSteps", List.of("Verifikasi melalui kanal resmi sebelum bertindak"),
                    "extracted", List.of()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Gagal membentuk respons AI mock", exception);
        }
    }

    private String extractInput(String prompt) {
        int start = prompt.indexOf("INPUT:\n\"\"\"\n");
        if (start < 0) {
            return "";
        }
        start += "INPUT:\n\"\"\"\n".length();
        int end = prompt.indexOf("\n\"\"\"", start);
        return end < 0 ? prompt.substring(start) : prompt.substring(start, end);
    }
}
