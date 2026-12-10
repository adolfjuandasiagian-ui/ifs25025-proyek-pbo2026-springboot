package com.cekdulu.domain.entity;

public enum JenisPenipuan {
    MENGAKU_KELUARGA("mengaku keluarga atau kenalan"),
    FILE_APK("file aplikasi (APK) berbahaya"),
    UNDIAN_PALSU("hadiah atau undian palsu"),
    PINJOL_ILEGAL("pinjaman online ilegal"),
    PHISHING("pencurian data (phishing)"),
    INVESTASI_BODONG("investasi bodong"),
    LOWONGAN_PALSU("lowongan kerja palsu"),
    BELANJA_PALSU("belanja online palsu"),
    LAINNYA("penipuan lainnya");

    private final String label;

    JenisPenipuan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}