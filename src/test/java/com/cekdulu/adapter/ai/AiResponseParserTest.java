package com.cekdulu.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.exception.AiServiceException;

class AiResponseParserTest {
    private final AiResponseParser parser = new AiResponseParser(new ObjectMapper());

    @Test
    void membacaJsonDanMenormalisasiNilaiDaftar() {
        HasilPemeriksaan result = parser.parse("""
                {"riskScore":72,"indicators":["  otp ", "", 2],
                 "summary":" ringkasan ","safeSteps":[" verifikasi "],"extracted":["nomor"]}
                """);

        assertEquals(0.72, result.skor());
        assertEquals(java.util.List.of("otp"), result.indikator());
        assertEquals("ringkasan", result.ringkasan());
        assertEquals(java.util.List.of("verifikasi"), result.langkahAman());
        assertEquals(java.util.List.of("nomor"), result.dataTerekstrak());
    }

    @Test
    void membacaJsonDalamMarkdownDanMenanganiFieldOpsional() {
        HasilPemeriksaan result = parser.parse("""
                ```json
                {"riskScore":0.2,"indicators":"bukan-array"}
                ```
                """);

        assertEquals(0.2, result.skor());
        assertEquals(java.util.List.of(), result.indikator());
        assertEquals("", result.ringkasan());
    }

    @Test
    void menolakJsonTidakValidDanSkorDiLuarRentang() {
        assertThrows(AiServiceException.class, () -> parser.parse("bukan json"));
        assertThrows(AiServiceException.class, () -> parser.parse(null));
        assertThrows(AiServiceException.class,
                () -> parser.parse("{\"riskScore\":101}"));
    }
}
