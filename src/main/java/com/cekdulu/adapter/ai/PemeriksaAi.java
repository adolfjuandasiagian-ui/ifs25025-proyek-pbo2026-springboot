package com.cekdulu.adapter.ai;

import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.checker.Pemeriksa;
import com.cekdulu.domain.entity.ItemPeriksa;
import com.cekdulu.domain.repository.IAiAnalyzer;
import com.cekdulu.domain.repository.IAiClient;

public class PemeriksaAi implements Pemeriksa, IAiAnalyzer {
    private final IAiClient aiClient;
    private final PromptBuilder promptBuilder;
    private final AiResponseParser responseParser;

    public PemeriksaAi(IAiClient aiClient, PromptBuilder promptBuilder, AiResponseParser responseParser) {
        this.aiClient = aiClient;
        this.promptBuilder = promptBuilder;
        this.responseParser = responseParser;
    }

    @Override
    public boolean mendukung(ItemPeriksa item) {
        return true;
    }

    @Override
    public HasilPemeriksaan periksa(ItemPeriksa item) {
        String prompt = promptBuilder.bangunPromptAnalisis(item.getJenis().name(), item.getIsi());
        return responseParser.parse(aiClient.generate(prompt));
    }

    public String jelaskan(
            double score, String risk, java.util.List<String> indicators, String mode) {
        return aiClient.generate(promptBuilder.bangunPromptPenjelasan(score, risk, indicators, mode));
    }
}
