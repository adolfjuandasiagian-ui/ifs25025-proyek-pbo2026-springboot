package com.cekdulu.domain.entity;

import com.cekdulu.domain.exception.ValidationException;

public class NomorRekening extends ItemPeriksa {
    private final String nomorTernormalisasi;

    public NomorRekening(String isi) {
        super(isi);
        this.nomorTernormalisasi = getIsi().replaceAll("[\\s-]", "");
    }

    @Override
    public JenisInput getJenis() {
        return JenisInput.NOMOR_REKENING;
    }

    @Override
    protected void validasiKhusus() {
        if (!nomorTernormalisasi.matches("\\d{6,20}")) {
            throw new ValidationException("Nomor rekening harus terdiri dari 6-20 digit");
        }
    }

    public String getNomorTernormalisasi() {
        return nomorTernormalisasi;
    }
}
