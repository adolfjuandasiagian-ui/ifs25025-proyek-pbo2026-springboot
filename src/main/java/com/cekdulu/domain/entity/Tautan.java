package com.cekdulu.domain.entity;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

import com.cekdulu.domain.exception.ValidationException;

public class Tautan extends ItemPeriksa {
    public Tautan(String isi) {
        super(isi);
    }

    @Override
    public JenisInput getJenis() {
        return JenisInput.TAUTAN;
    }

    @Override
    protected void validasiKhusus() {
        URI uri = toUri();
        if (uri.getHost() == null
                || !("http".equalsIgnoreCase(uri.getScheme())
                        || "https".equalsIgnoreCase(uri.getScheme()))) {
            throw new ValidationException("Tautan harus berupa URL http atau https yang valid");
        }
    }

    public String getDomain() {
        validasi();
        return toUri().getHost().toLowerCase(Locale.ROOT);
    }

    private URI toUri() {
        try {
            return new URI(getIsi());
        } catch (URISyntaxException exception) {
            throw new ValidationException("Tautan harus berupa URL http atau https yang valid");
        }
    }
}
