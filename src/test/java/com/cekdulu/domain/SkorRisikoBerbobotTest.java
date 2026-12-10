package com.cekdulu.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.checker.SkorRisikoBerbobot;

class SkorRisikoBerbobotTest {
    @Test
    void risikoAiTidakDirendahkanOlehPemeriksaYangTidakMenemukanTanda() {
        double score = new SkorRisikoBerbobot().hitung(List.of(
                new HasilPemeriksaan(0, List.of()),
                new HasilPemeriksaan(0.72, List.of("indikasi AI"))));

        assertEquals(0.72, score, 0.0001);
    }

    @Test
    void beberapaIndikatorMeningkatkanRisikoGabungan() {
        double score = new SkorRisikoBerbobot().hitung(List.of(
                new HasilPemeriksaan(0.4, List.of()),
                new HasilPemeriksaan(0.5, List.of())));

        assertEquals(0.7, score, 0.0001);
    }
}
