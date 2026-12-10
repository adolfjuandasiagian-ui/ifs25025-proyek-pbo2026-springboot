package com.cekdulu.domain.entity;

public enum TingkatRisiko {
    AMAN("Aman"),
    WASPADA("Waspada"),
    BAHAYA("Bahaya");

    public static final double AMBANG_WASPADA = 0.35;
    public static final double AMBANG_BAHAYA = 0.70;

    private final String label;

    TingkatRisiko(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TingkatRisiko dariSkor(double skor) {
        if (skor >= AMBANG_BAHAYA) {
            return BAHAYA;
        }
        if (skor >= AMBANG_WASPADA) {
            return WASPADA;
        }
        return AMAN;
    }
}