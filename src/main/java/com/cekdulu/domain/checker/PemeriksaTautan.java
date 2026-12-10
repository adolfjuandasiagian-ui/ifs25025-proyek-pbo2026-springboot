package com.cekdulu.domain.checker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.cekdulu.domain.entity.ItemPeriksa;
import com.cekdulu.domain.entity.Tautan;

public class PemeriksaTautan implements Pemeriksa {
    private static final List<String> SHORTENERS =
            List.of("bit.ly", "tinyurl.com", "t.co", "cutt.ly", "rb.gy");
    private static final List<String> RISKY_TLDS =
            List.of(".tk", ".top", ".xyz", ".click", ".work");
    @Override
    public boolean mendukung(ItemPeriksa item) {
        return item instanceof Tautan;
    }

    @Override
    public HasilPemeriksaan periksa(ItemPeriksa item) {
        if (!mendukung(item)) {
            throw new IllegalArgumentException("Pemeriksa ini hanya menerima tautan");
        }
        Tautan tautan = (Tautan) item;
        String domain = tautan.getDomain().toLowerCase(Locale.ROOT);
        List<String> indikator = new ArrayList<>();
        if (SHORTENERS.contains(domain)) {
            indikator.add("Tautan memakai layanan pemendek sehingga tujuan akhirnya tersembunyi");
        }
        if (RISKY_TLDS.stream().anyMatch(domain::endsWith)) {
            indikator.add("Domain menggunakan akhiran yang perlu diverifikasi dengan hati-hati");
        }
        if (tautan.getIsi().regionMatches(true, 0, "http://", 0, 7)) {
            indikator.add("Tautan tidak menggunakan koneksi HTTPS");
        }
        double skor = Math.min(0.8, indikator.size() * 0.28);
        return new HasilPemeriksaan(skor, indikator);
    }
}
