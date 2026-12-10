package com.cekdulu.domain.entity;

import java.time.Instant;

import com.cekdulu.domain.exception.ValidationException;

public class RelasiKeluarga {
    private Long id;

    private String usernamePengguna;

    private String usernamePendamping;

    private StatusPendamping status;

    private Instant dibuatPada;

    public RelasiKeluarga(String usernamePengguna, String usernamePendamping) {
        if (usernamePengguna == null || usernamePengguna.isBlank()
                || usernamePendamping == null || usernamePendamping.isBlank()
                || usernamePengguna.equalsIgnoreCase(usernamePendamping)) {
            throw new ValidationException("Relasi pendamping tidak valid");
        }
        this.usernamePengguna = usernamePengguna.trim();
        this.usernamePendamping = usernamePendamping.trim();
        this.status = StatusPendamping.MENUNGGU;
        this.dibuatPada = Instant.now();
    }

    public static RelasiKeluarga fromPersistence(
            Long id,
            String usernamePengguna,
            String usernamePendamping,
            StatusPendamping status,
            Instant dibuatPada) {
        RelasiKeluarga relasi = new RelasiKeluarga(usernamePengguna, usernamePendamping);
        relasi.id = id;
        relasi.status = status;
        relasi.dibuatPada = dibuatPada;
        return relasi;
    }

    public void putuskan(String username, boolean diterima) {
        if (status != StatusPendamping.MENUNGGU
                || !usernamePendamping.equalsIgnoreCase(username)) {
            throw new ValidationException("Permintaan ini tidak dapat diputuskan oleh akun ini");
        }
        status = diterima ? StatusPendamping.AKTIF : StatusPendamping.DITOLAK;
    }

    public Long getId() { return id; }
    public String getUsernamePengguna() { return usernamePengguna; }
    public String getUsernamePendamping() { return usernamePendamping; }
    public StatusPendamping getStatus() { return status; }
    public Instant getDibuatPada() { return dibuatPada; }
}
