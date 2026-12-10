package com.cekdulu.domain.checker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import com.cekdulu.domain.entity.ItemPeriksa;
import com.cekdulu.domain.entity.PesanTeks;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.repository.IPolaPenipuanRepository;

public class PemeriksaPolaPesan implements Pemeriksa {
    private static final List<Pattern> POLA = List.of(
            Pattern.compile("\\b(otp|kode verifikasi|kata sandi|password|pin atm)\\b"),
            Pattern.compile("\\b(transfer|kirim uang|biaya admin|uang muka)\\b"),
            Pattern.compile("\\b(akun.*(blokir|ditutup)|mendesak|segera.*(klik|bayar))\\b"),
            Pattern.compile("\\b(hadiah|menang undian|investasi pasti|kerja mudah)\\b"),
            Pattern.compile("\\b(apk|aplikasi.*(undangan|resi|tagihan))\\b"));
    private final IPolaPenipuanRepository polaRepository;

    public PemeriksaPolaPesan() {
        this(null);
    }

    public PemeriksaPolaPesan(IPolaPenipuanRepository polaRepository) {
        this.polaRepository = polaRepository;
    }

    @Override
    public boolean mendukung(ItemPeriksa item) {
        return item instanceof PesanTeks;
    }

    @Override
    public HasilPemeriksaan periksa(ItemPeriksa item) {
        if (!mendukung(item)) {
            throw new IllegalArgumentException("Pemeriksa ini hanya menerima pesan teks");
        }
        String teks = item.getIsi().toLowerCase(Locale.ROOT);
        List<String> indikator = new ArrayList<>();
        boolean polaAdminCocok = false;
        for (Pattern pola : POLA) {
            if (pola.matcher(teks).find()) {
                indikator.add("Pesan memuat pola permintaan atau tekanan yang umum pada penipuan");
            }
        }
        if (polaRepository != null) {
            for (PolaPenipuan pola : polaRepository.findAktif()) {
                if (teks.contains(pola.getKataKunci())) {
                    indikator.add("Cocok dengan pola yang dikonfigurasi admin: " + pola.getDeskripsi());
                    polaAdminCocok = true;
                }
            }
        }
        double skor = polaAdminCocok ? 0.75 : Math.min(0.9, indikator.size() * 0.22);
        return new HasilPemeriksaan(skor, indikator.stream().distinct().toList());
    }
}
