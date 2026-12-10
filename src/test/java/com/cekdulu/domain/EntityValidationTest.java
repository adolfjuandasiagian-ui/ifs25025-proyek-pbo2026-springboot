package com.cekdulu.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.StatusPendamping;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.ValidationException;

class EntityValidationTest {
    @Test
    void userMemvalidasiDataDanMenormalkanInput() {
        User user = new User(1, " sari ", " Sari ", "hash", " photo.png ", Role.USER);

        assertEquals("sari", user.getUsername());
        assertEquals("Sari", user.getName());
        assertEquals("photo.png", user.getProfilePhotoPath());
        assertEquals(Role.USER, user.getRole());
        assertEquals(1, user.getId());
        assertThrows(ValidationException.class,
                () -> new User(-1, "sari", "Sari", "hash", null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, null, "Sari", "hash", null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, " ", "Sari", "hash", null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, "sari", null, "hash", null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, "sari", " ", "hash", null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, "sari", "Sari", null, null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, "sari", "Sari", " ", null, Role.USER));
        assertThrows(ValidationException.class,
                () -> new User(0, "sari", "Sari", "hash", null, null));
        assertNull(new User(0, "sari", "Sari", "hash", " ", Role.USER).getProfilePhotoPath());
    }

    @Test
    void skorPemeriksaanMenolakNilaiTidakValidDanMenyalinDaftar() {
        HasilPemeriksaan result = new HasilPemeriksaan(
                0.5, List.of("indikator"), null, null, null);

        assertEquals(List.of("indikator"), result.indikator());
        assertEquals(List.of(), result.langkahAman());
        assertEquals(List.of(), result.dataTerekstrak());
        assertEquals("", result.ringkasan());
        assertThrows(IllegalArgumentException.class, () -> new HasilPemeriksaan(
                Double.NaN, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new HasilPemeriksaan(
                Double.POSITIVE_INFINITY, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new HasilPemeriksaan(-0.1, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new HasilPemeriksaan(1.1, List.of()));
    }

    @Test
    void polaMenolakDataInvalidDanDapatDinonaktifkan() {
        PolaPenipuan pattern = new PolaPenipuan(JenisPenipuan.PHISHING, " OTP ", "deskripsi");
        assertEquals("otp", pattern.getKataKunci());
        assertTrue(pattern.isAktif());
        pattern.nonaktifkan();
        assertFalse(pattern.isAktif());

        assertThrows(ValidationException.class,
                () -> new PolaPenipuan(null, "otp", "deskripsi"));
        assertThrows(ValidationException.class,
                () -> new PolaPenipuan(JenisPenipuan.PHISHING, " ", "deskripsi"));
        assertThrows(ValidationException.class,
                () -> new PolaPenipuan(JenisPenipuan.PHISHING, "x".repeat(201), "deskripsi"));
        assertThrows(ValidationException.class,
                () -> new PolaPenipuan(JenisPenipuan.PHISHING, "otp", " "));
        assertThrows(ValidationException.class,
                () -> new PolaPenipuan(JenisPenipuan.PHISHING, "otp", "x".repeat(501)));
    }

    @Test
    void relasiMemvalidasiIdentitasDanHakUntukMemutuskan() {
        RelasiKeluarga relation = new RelasiKeluarga("pemilik", "pendamping");
        assertEquals(StatusPendamping.MENUNGGU, relation.getStatus());
        relation.putuskan("PENDAMPING", true);
        assertEquals(StatusPendamping.AKTIF, relation.getStatus());
        assertThrows(ValidationException.class, () -> relation.putuskan("pendamping", false));
        assertThrows(ValidationException.class, () -> new RelasiKeluarga(null, "pendamping"));
        assertThrows(ValidationException.class, () -> new RelasiKeluarga(" ", "pendamping"));
        assertThrows(ValidationException.class, () -> new RelasiKeluarga("pemilik", " "));
        assertThrows(ValidationException.class, () -> new RelasiKeluarga("Sari", "sari"));

        RelasiKeluarga pending = new RelasiKeluarga("pemilik", "pendamping");
        assertThrows(ValidationException.class, () -> pending.putuskan("pengguna", true));
        pending.putuskan("pendamping", false);
        assertEquals(StatusPendamping.DITOLAK, pending.getStatus());
    }

    @Test
    void notifikasiMemvalidasiPenerimaDanKonten() {
        Notifikasi notification = Notifikasi.fromPersistence(
                4L, " sari ", " Info ", " Pesan ", " tautan ", true, Instant.EPOCH);
        assertEquals(4L, notification.getId());
        assertEquals("sari", notification.getUsername());
        assertEquals("Info", notification.getJudul());
        assertEquals("Pesan", notification.getPesan());
        assertEquals("tautan", notification.getTautan());
        assertEquals(Instant.EPOCH, notification.getDibuatPada());
        assertTrue(notification.isDibaca());

        assertThrows(ValidationException.class, () -> new Notifikasi(null, "Info", "Pesan", null));
        assertThrows(ValidationException.class, () -> new Notifikasi(" ", "Info", "Pesan", null));
        assertThrows(ValidationException.class, () -> new Notifikasi("sari", null, "Pesan", null));
        assertThrows(ValidationException.class, () -> new Notifikasi("sari", " ", "Pesan", null));
        assertThrows(ValidationException.class, () -> new Notifikasi("sari", "Info", null, null));
        assertThrows(ValidationException.class, () -> new Notifikasi("sari", "Info", " ", null));
        assertNull(new Notifikasi("sari", "Info", "Pesan", null).getTautan());
    }
}
