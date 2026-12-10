package com.cekdulu.domain.entity;

import com.cekdulu.domain.exception.ValidationException;

/**
 * Induk semua jenis input yang bisa diperiksa. Tiap turunan tahu jenisnya
 * dan aturan validasinya sendiri (polimorfisme).
 */
public abstract class ItemPeriksa {
    private final String isi;

    protected ItemPeriksa(String isi) {
        this.isi = isi == null ? "" : isi.trim();
    }

    public String getIsi() {
        return isi;
    }

    public abstract JenisInput getJenis();

    /** Aturan validasi khusus tiap jenis. Lempar ValidationException bila salah. */
    protected abstract void validasiKhusus();

    /** Template method: validasi umum dulu, lalu validasi khusus. */
    public final void validasi() {
        if (isi.isBlank()) {
            throw new ValidationException("Isi yang diperiksa tidak boleh kosong");
        }
        validasiKhusus();
    }

    /** Factory method: membuat objek yang sesuai jenis input. */
    public static ItemPeriksa buat(JenisInput jenis, String isi) {
        if (jenis == null) {
            throw new ValidationException("Jenis pemeriksaan wajib dipilih");
        }
        return switch (jenis) {
            case PESAN_TEKS -> new PesanTeks(isi);
            case TAUTAN -> new Tautan(isi);
            case NOMOR_REKENING -> new NomorRekening(isi);
            case NOMOR_TELEPON -> new NomorTelepon(isi);
        };
    }
}