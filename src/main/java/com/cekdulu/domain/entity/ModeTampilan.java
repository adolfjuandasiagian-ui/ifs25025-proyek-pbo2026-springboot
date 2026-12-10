package com.cekdulu.domain.entity;

public enum ModeTampilan {
    SEDERHANA("Sederhana"),
    DETAIL("Detail");

    private final String label;

    ModeTampilan(String label) { this.label = label; }
    public String getLabel() { return label; }
}
