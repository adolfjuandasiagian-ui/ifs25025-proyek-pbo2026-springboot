package com.cekdulu.domain.entity;

import com.cekdulu.domain.exception.ValidationException;

public class KartuEdukasi {
    private Long id;

    private JenisPenipuan jenisPenipuan;

    private String judul;

    private String isi;

    private boolean aktif;

    public KartuEdukasi(JenisPenipuan jenisPenipuan, String judul, String isi) {
        if (jenisPenipuan == null || judul == null || judul.isBlank()
                || isi == null || isi.isBlank()) {
            throw new ValidationException("Jenis, judul, dan isi edukasi wajib diisi");
        }
        this.jenisPenipuan = jenisPenipuan;
        this.judul = judul.trim();
        this.isi = isi.trim();
        this.aktif = true;
    }

    public static KartuEdukasi fromPersistence(
            Long id, JenisPenipuan jenisPenipuan, String judul, String isi, boolean aktif) {
        KartuEdukasi kartu = new KartuEdukasi(jenisPenipuan, judul, isi);
        kartu.id = id;
        kartu.aktif = aktif;
        return kartu;
    }

    public Long getId() { return id; }
    public JenisPenipuan getJenisPenipuan() { return jenisPenipuan; }
    public String getJudul() { return judul; }
    public String getIsi() { return isi; }
    public boolean isAktif() { return aktif; }
}
