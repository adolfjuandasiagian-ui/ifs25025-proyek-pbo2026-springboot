package com.cekdulu.domain.checker;

import java.util.List;

public record HasilPemeriksaan(
        double skor,
        List<String> indikator,
        String ringkasan,
        List<String> langkahAman,
        List<String> dataTerekstrak) {

    public HasilPemeriksaan {
        if (Double.isNaN(skor) || Double.isInfinite(skor) || skor < 0 || skor > 1) {
            throw new IllegalArgumentException("Skor harus berada di antara 0 dan 1");
        }
        indikator = List.copyOf(indikator == null ? List.of() : indikator);
        langkahAman = List.copyOf(langkahAman == null ? List.of() : langkahAman);
        dataTerekstrak = List.copyOf(dataTerekstrak == null ? List.of() : dataTerekstrak);
        ringkasan = ringkasan == null ? "" : ringkasan.trim();
    }

    public HasilPemeriksaan(double skor, List<String> indikator) {
        this(skor, indikator, "", List.of(), List.of());
    }
}
