package com.cekdulu.domain.explanation;

import java.util.stream.Collectors;

import com.cekdulu.domain.entity.HasilAnalisis;

public class PenjelasanDetail implements PenjelasanStrategy {
    @Override
    public String susun(HasilAnalisis hasil) {
        String indikator = hasil.getIndikator().isEmpty()
                ? "Tidak ada indikator khusus yang terdeteksi."
                : hasil.getIndikator().stream()
                        .map(item -> "- " + item)
                        .collect(Collectors.joining("\n"));
        String langkah = hasil.getLangkahAman().isEmpty()
                ? "- Verifikasi informasi melalui kanal resmi.\n- Jangan bagikan kata sandi atau kode OTP."
                : hasil.getLangkahAman().stream()
                        .map(item -> "- " + item)
                        .collect(Collectors.joining("\n"));
        return "Risiko " + hasil.getTingkatRisiko().getLabel()
                + " (skor " + Math.round(hasil.getSkor() * 100) + "%).\n"
                + indikator + "\nLangkah aman:\n" + langkah;
    }
}
