package com.cekdulu.domain.checker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.entity.PesanTeks;
import com.cekdulu.domain.entity.Tautan;

class PemeriksaTautanTest {
    private final PemeriksaTautan pemeriksa = new PemeriksaTautan();

    @Test
    void mendukungTautanDanMenolakJenisInputLain() {
        assertTrue(pemeriksa.mendukung(new Tautan("https://contoh.id")));
        assertFalse(pemeriksa.mendukung(new PesanTeks("pesan")));
        assertThrows(IllegalArgumentException.class,
                () -> pemeriksa.periksa(new PesanTeks("pesan")));
    }

    @Test
    void tautanAmanTidakMemilikiIndikator() {
        HasilPemeriksaan hasil = pemeriksa.periksa(new Tautan("https://contoh.id"));

        assertEquals(0, hasil.skor());
        assertTrue(hasil.indikator().isEmpty());
    }

    @Test
    void menandaiPemendekDanKoneksiHttp() {
        HasilPemeriksaan hasil = pemeriksa.periksa(new Tautan("http://bit.ly/aman"));

        assertEquals(0.56, hasil.skor());
        assertEquals(2, hasil.indikator().size());
    }

    @Test
    void mengenaliDomainBerisikoTanpaPemendek() {
        HasilPemeriksaan hasil = pemeriksa.periksa(new Tautan("https://contoh.top"));

        assertEquals(0.28, hasil.skor());
        assertEquals(1, hasil.indikator().size());
    }
}
