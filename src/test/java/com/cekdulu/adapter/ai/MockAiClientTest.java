package com.cekdulu.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class MockAiClientTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MockAiClient client = new MockAiClient(objectMapper);

    @Test
    void menjelaskanHasilDenganInstruksiBaku() {
        assertTrue(client.generate("Jelaskan hasil pemeriksaan ini")
                .startsWith("Jangan mengambil tindakan terburu-buru."));
    }

    @Test
    void menilaiInputMencurigakanTanpaPekaHurufBesarKecil() throws Exception {
        JsonNode result = objectMapper.readTree(client.generate("""
                Periksa pesan berikut.
                INPUT:
                \"\"\"
                KIRIM OTP sekarang
                \"\"\"
                """));

        assertEquals(0.72, result.path("riskScore").asDouble());
        assertEquals(1, result.path("indicators").size());
    }

    @Test
    void inputTanpaTandaMencurigakanDinilaiRendah() throws Exception {
        JsonNode result = objectMapper.readTree(client.generate("prompt tanpa bagian input"));

        assertEquals(0.08, result.path("riskScore").asDouble());
        assertEquals(0, result.path("indicators").size());
    }

    @Test
    void mengambilInputSampaiAkhirPromptJikaDelimiterPenutupTidakAda() throws Exception {
        JsonNode result = objectMapper.readTree(client.generate("""
                INPUT:
                \"\"\"
                hadiah
                """));

        assertEquals(0.72, result.path("riskScore").asDouble());
    }
}
