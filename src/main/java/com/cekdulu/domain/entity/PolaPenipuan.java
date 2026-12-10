package com.cekdulu.domain.entity;

import java.time.Instant;
import java.util.Locale;

import com.cekdulu.domain.exception.ValidationException;

public class PolaPenipuan {
    private Long id;

    private JenisPenipuan jenisPenipuan;

    private String kataKunci;

    private String deskripsi;

    private boolean aktif;

    private Instant dibuatPada;

    public PolaPenipuan(JenisPenipuan jenisPenipuan, String kataKunci, String deskripsi) {
        if (jenisPenipuan == null) {
            throw new ValidationException("Jenis penipuan wajib dipilih");
        }
        if (kataKunci == null || kataKunci.isBlank() || kataKunci.length() > 200) {
            throw new ValidationException("Kata kunci wajib diisi (maksimal 200 karakter)");
        }
        if (deskripsi == null || deskripsi.isBlank() || deskripsi.length() > 500) {
            throw new ValidationException("Deskripsi wajib diisi (maksimal 500 karakter)");
        }
        this.jenisPenipuan = jenisPenipuan;
        this.kataKunci = kataKunci.trim().toLowerCase(Locale.ROOT);
        this.deskripsi = deskripsi.trim();
        this.aktif = true;
        this.dibuatPada = Instant.now();
    }

    public static PolaPenipuan fromPersistence(
            Long id,
            JenisPenipuan jenisPenipuan,
            String kataKunci,
            String deskripsi,
            boolean aktif,
            Instant dibuatPada) {
        PolaPenipuan pola = new PolaPenipuan(jenisPenipuan, kataKunci, deskripsi);
        pola.id = id;
        pola.aktif = aktif;
        pola.dibuatPada = dibuatPada;
        return pola;
    }

    public void nonaktifkan() { this.aktif = false; }
    public Long getId() { return id; }
    public JenisPenipuan getJenisPenipuan() { return jenisPenipuan; }
    public String getKataKunci() { return kataKunci; }
    public String getDeskripsi() { return deskripsi; }
    public boolean isAktif() { return aktif; }
    public Instant getDibuatPada() { return dibuatPada; }
}
