package com.cekdulu.framework.api;

import java.time.Instant;
import java.util.List;

import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.TingkatRisiko;

public record RiwayatResponse(
        Long id,
        JenisInput jenis,
        String isi,
        double skor,
        TingkatRisiko tingkatRisiko,
        List<String> indikator,
        String penjelasan,
        Instant dibuatPada) {
    public static RiwayatResponse from(RiwayatPeriksa entity) {
        return new RiwayatResponse(
                entity.getId(),
                entity.getJenis(),
                entity.getIsi(),
                entity.getSkor(),
                entity.getTingkatRisiko(),
                entity.getIndikator(),
                entity.getPenjelasan(),
                entity.getDibuatPada());
    }
}
