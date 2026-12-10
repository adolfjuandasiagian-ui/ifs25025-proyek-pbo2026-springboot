package com.cekdulu.domain.entity;

import com.cekdulu.domain.exception.ValidationException;

public class NomorTelepon extends ItemPeriksa {
    private final String nomorTernormalisasi;

    public NomorTelepon(String isi) {
        super(isi);
        this.nomorTernormalisasi = getIsi().replaceAll("[\\s()-]", "");
    }

    @Override
    public JenisInput getJenis() {
        return JenisInput.NOMOR_TELEPON;
    }

    @Override
    protected void validasiKhusus() {
        if (!nomorTernormalisasi.matches("(?:\\+?62|0)8[1-9]\\d{6,11}")) {
            throw new ValidationException("Nomor telepon Indonesia tidak valid");
        }
    }

    public String getNomorTernormalisasi() {
        if (nomorTernormalisasi.startsWith("+62")) {
            return "0" + nomorTernormalisasi.substring(3);
        }
        if (nomorTernormalisasi.startsWith("62")) {
            return "0" + nomorTernormalisasi.substring(2);
        }
        return nomorTernormalisasi;
    }
}
