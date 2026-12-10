package com.cekdulu.domain.explanation;

import com.cekdulu.domain.entity.HasilAnalisis;
import com.cekdulu.domain.entity.TingkatRisiko;

public class PenjelasanSederhana implements PenjelasanStrategy {
    @Override
    public String susun(HasilAnalisis hasil) {
        if (hasil.getTingkatRisiko() == TingkatRisiko.BAHAYA) {
            return "Berisiko tinggi. Jangan klik tautan, kirim uang, atau bagikan kode OTP.";
        }
        if (hasil.getTingkatRisiko() == TingkatRisiko.WASPADA) {
            return "Ada tanda yang perlu diperiksa. Pastikan pengirim lewat saluran resmi sebelum bertindak.";
        }
        return "Belum ditemukan tanda kuat penipuan. Tetap periksa identitas dan jangan bagikan data rahasia.";
    }
}
