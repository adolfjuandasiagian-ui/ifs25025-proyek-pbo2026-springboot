package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.cekdulu.adapter.ai.AiResponseParser;
import com.cekdulu.adapter.ai.PemeriksaAi;
import com.cekdulu.adapter.ai.PromptBuilder;
import com.cekdulu.domain.checker.PemeriksaFactory;
import com.cekdulu.domain.checker.PemeriksaPolaPesan;
import com.cekdulu.domain.checker.SkorRisikoBerbobot;
import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.ModeTampilan;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.cekdulu.domain.exception.AiServiceException;
import com.cekdulu.domain.repository.IAiClient;
import com.cekdulu.domain.repository.IRiwayatRepository;

class PeriksaUseCaseTest {
    @Test
    void aturanTetapMemberiHasilKetikaLayananAiGagal() {
        IAiClient failingClient = prompt -> {
            throw new AiServiceException("offline");
        };
        PemeriksaAi pemeriksaAi = new PemeriksaAi(
                failingClient, new PromptBuilder(), new AiResponseParser(new ObjectMapper()));
        PeriksaUseCase useCase = new PeriksaUseCase(
                new PemeriksaFactory(java.util.List.of(new PemeriksaPolaPesan())),
                pemeriksaAi,
                new SkorRisikoBerbobot(),
                event -> { },
                mock(IRiwayatRepository.class));

        var hasil = useCase.periksa(
                JenisInput.PESAN_TEKS,
                "Segera transfer uang dan kirim kode OTP",
                ModeTampilan.SEDERHANA);

        assertEquals(TingkatRisiko.WASPADA, hasil.getTingkatRisiko());
        assertTrue(hasil.getPenjelasan().contains("Ada tanda"));
    }
}
