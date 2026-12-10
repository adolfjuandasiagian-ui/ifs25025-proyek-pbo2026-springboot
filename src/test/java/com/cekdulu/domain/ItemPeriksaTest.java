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

        var noPlus = (com.cekdulu.domain.entity.NomorTelepon)
                ItemPeriksa.buat(JenisInput.NOMOR_TELEPON, "6281234567890");
        assertEquals("081234567890", noPlus.getNomorTernormalisasi());

        var local = (com.cekdulu.domain.entity.NomorTelepon)
                ItemPeriksa.buat(JenisInput.NOMOR_TELEPON, "081234567890");
        assertEquals("081234567890", local.getNomorTernormalisasi());
        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.NOMOR_TELEPON, "123456").validasi());
    }

    @Test
    void nomorRekeningMemerlukanDigitDalamRentangYangDidukung() {
        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.NOMOR_REKENING, "1234").validasi());

        var account = (com.cekdulu.domain.entity.NomorRekening)
                ItemPeriksa.buat(JenisInput.NOMOR_REKENING, "123456-7890");
        account.validasi();
        assertEquals("1234567890", account.getNomorTernormalisasi());
        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.NOMOR_REKENING, "1".repeat(21)).validasi());
    }

    @Test
    void memvalidasiJenisIsiDanBatasPanjangPesan() {
        assertThrows(ValidationException.class, () -> ItemPeriksa.buat(null, "isi"));
        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.PESAN_TEKS, " ").validasi());
        assertThrows(ValidationException.class,
                () -> ItemPeriksa.buat(JenisInput.PESAN_TEKS, "x".repeat(10_001)).validasi());
        ItemPeriksa message = ItemPeriksa.buat(JenisInput.PESAN_TEKS, " pesan ");
        message.validasi();
        assertEquals("pesan", message.getIsi());
        assertEquals(JenisInput.PESAN_TEKS, message.getJenis());
    }
}
