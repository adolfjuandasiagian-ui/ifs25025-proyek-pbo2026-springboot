package com.cekdulu.domain.checker;

import java.util.List;

public class SkorRisikoBerbobot implements SkorRisikoStrategy {
    @Override
    public double hitung(List<HasilPemeriksaan> hasil) {
        if (hasil == null || hasil.isEmpty()) {
            return 0;
        }
        double sisaRisiko = 1;
        for (HasilPemeriksaan pemeriksaan : hasil) {
            sisaRisiko *= 1 - pemeriksaan.skor();
        }
        return 1 - sisaRisiko;
    }
}
