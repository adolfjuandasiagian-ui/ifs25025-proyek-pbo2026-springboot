package com.cekdulu.domain.entity;

public enum JenisInput {
    PESAN_TEKS("Pesan teks"),
    TAUTAN("Tautan"),
    NOMOR_REKENING("Nomor rekening"),
    NOMOR_TELEPON("Nomor telepon");

    private final String label;

    JenisInput(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
