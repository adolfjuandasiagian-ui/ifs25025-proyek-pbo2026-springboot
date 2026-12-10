package com.cekdulu.domain.entity;

import com.cekdulu.domain.exception.ValidationException;

public class PesanTeks extends ItemPeriksa {
    private static final int MAX_LENGTH = 10_000;

    public PesanTeks(String isi) {
        super(isi);
    }

    @Override
    public JenisInput getJenis() {
        return JenisInput.PESAN_TEKS;
    }

    @Override
    protected void validasiKhusus() {
        if (getIsi().length() > MAX_LENGTH) {
            throw new ValidationException("Pesan maksimal " + MAX_LENGTH + " karakter");
        }
    }
}
