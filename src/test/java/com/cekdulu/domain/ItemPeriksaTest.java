package com.cekdulu.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.entity.ItemPeriksa;
import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.exception.ValidationException;

class ItemPeriksaTest {
    @Test
    void tautanMemvalidasiSkemaDanMengambilDomain() {
        var link = ItemPeriksa.buat(JenisInput.TAUTAN, "https://contoh.id/periksa");
        link.validasi();
        assertEquals("contoh.id", ((com.cekdulu.domain.entity.Tautan) link).getDomain());

        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.TAUTAN, "javascript:alert(1)").validasi());
        assertThrows(ValidationException.class,
                () -> ((com.cekdulu.domain.entity.Tautan)
                        ItemPeriksa.buat(JenisInput.TAUTAN, "https://[")).getDomain());
    }

    @Test
    void nomorTeleponMenormalisasiKodeNegaraIndonesia() {
        var phone = (com.cekdulu.domain.entity.NomorTelepon)
                ItemPeriksa.buat(JenisInput.NOMOR_TELEPON, "+62 812-3456-7890");
        phone.validasi();
        assertEquals("081234567890", phone.getNomorTernormalisasi());
    }

    @Test
    void nomorRekeningMemerlukanDigitDalamRentangYangDidukung() {
        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.NOMOR_REKENING, "1234").validasi());
    }
}
