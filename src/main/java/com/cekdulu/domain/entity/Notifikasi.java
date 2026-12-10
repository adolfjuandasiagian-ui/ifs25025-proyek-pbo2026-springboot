package com.cekdulu.domain.entity;

import java.time.Instant;

import com.cekdulu.domain.exception.ValidationException;

public class Notifikasi {
    private Long id;

    private String username;

    private String judul;

    private String pesan;

    private String tautan;

    private boolean dibaca;

    private Instant dibuatPada;

    public Notifikasi(String username, String judul, String pesan, String tautan) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Penerima notifikasi wajib ditentukan");
        }
        if (judul == null || judul.isBlank() || pesan == null || pesan.isBlank()) {
            throw new ValidationException("Judul dan pesan notifikasi wajib diisi");
        }
        this.username = username.trim();
        this.judul = judul.trim();
        this.pesan = pesan.trim();
        this.tautan = tautan == null ? null : tautan.trim();
        this.dibuatPada = Instant.now();
    }

    public static Notifikasi fromPersistence(
            Long id,
            String username,
            String judul,
            String pesan,
            String tautan,
            boolean dibaca,
            Instant dibuatPada) {
        Notifikasi notifikasi = new Notifikasi(username, judul, pesan, tautan);
        notifikasi.id = id;
        notifikasi.dibaca = dibaca;
        notifikasi.dibuatPada = dibuatPada;
        return notifikasi;
    }

    public void tandaiDibaca() { dibaca = true; }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getJudul() { return judul; }
    public String getPesan() { return pesan; }
    public String getTautan() { return tautan; }
    public boolean isDibaca() { return dibaca; }
    public Instant getDibuatPada() { return dibuatPada; }
}
