package com.cekdulu.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.KartuEdukasi;
import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.StatusPendamping;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IKartuEdukasiRepository;
import com.cekdulu.domain.repository.INotifikasiRepository;
import com.cekdulu.domain.repository.IPolaPenipuanRepository;
import com.cekdulu.domain.repository.IRelasiKeluargaRepository;
import com.cekdulu.domain.repository.IRiwayatRepository;
import com.cekdulu.domain.repository.IUserRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cekdulu-jdbc-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "app.ai.provider=mock",
        "app.root-username=admin",
        "app.root-password=admin12345"
})
class JdbcRepositoryIntegrationTest {
    @Autowired private IUserRepository users;
    @Autowired private IRiwayatRepository history;
    @Autowired private IPolaPenipuanRepository patterns;
    @Autowired private INotifikasiRepository notifications;
    @Autowired private IRelasiKeluargaRepository relations;
    @Autowired private IKartuEdukasiRepository educationCards;

    @Test
    void seedCekDuluTersediaSetelahInisialisasi() {
        assertTrue(patterns.findAktif().stream()
                .anyMatch(pattern -> pattern.getKataKunci().equals("otp")));
        assertTrue(educationCards.findAktif().stream()
                .anyMatch(card -> card.getJudul().equals("Jangan bagikan kode OTP")));
    }

    @Test
    void repositoriesMenyimpanDanMemuatEntitasCekDulu() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String ownerName = "owner-" + suffix;
        String supporterName = "support-" + suffix;
        User owner = users.save(new User(0, ownerName, "Pemilik", "hash", null, Role.USER));
        users.save(new User(0, supporterName, "Pendamping", "hash", null, Role.PENDAMPING));
        assertTrue(owner.getId() > 0);
        assertEquals(ownerName, users.findById(owner.getId()).orElseThrow().getUsername());

        RiwayatPeriksa savedHistory = history.save(new RiwayatPeriksa(
                ownerName,
                JenisInput.PESAN_TEKS,
                "Segera kirim OTP",
                0.8,
                TingkatRisiko.BAHAYA,
                List.of("Permintaan kode rahasia"),
                "Jangan bagikan OTP."));
        assertNotNull(savedHistory.getId());
        assertEquals("Permintaan kode rahasia",
                history.findForUser(ownerName).getFirst().getIndikator().getFirst());
        assertTrue(history.findAll().stream()
                .anyMatch(item -> item.getId().equals(savedHistory.getId())));

        PolaPenipuan pattern = patterns.save(new PolaPenipuan(
                JenisPenipuan.PHISHING, "verifikasi akun", "Tautan meminta data akun"));
        assertTrue(patterns.findAktif().stream().anyMatch(item -> item.getId().equals(pattern.getId())));
        pattern.nonaktifkan();
        patterns.save(pattern);
        assertFalse(patterns.findAktif().stream().anyMatch(item -> item.getId().equals(pattern.getId())));

        Notifikasi notification = notifications.save(new Notifikasi(
                ownerName, "Peringatan", "Input berisiko tinggi", "hasil"));
        notification.tandaiDibaca();
        notifications.save(notification);
        assertTrue(notifications.findForUser(notification.getId(), ownerName)
                .orElseThrow().isDibaca());

        RelasiKeluarga relation = relations.save(new RelasiKeluarga(ownerName, supporterName));
        relation.putuskan(supporterName, true);
        relations.save(relation);
        assertEquals(StatusPendamping.AKTIF,
                relations.findByIdAndPendamping(relation.getId(), supporterName)
                        .orElseThrow().getStatus());

        KartuEdukasi card = educationCards.save(new KartuEdukasi(
                JenisPenipuan.PHISHING, "Periksa tautan", "Pastikan alamat situs resmi."));
        assertEquals(card.getId(), educationCards.findAktif().getFirst().getId());
    }

    @Test
    void repositoryMendukungPencarianPembaruanDanPenghapusan() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String username = "repository-" + suffix;
        String supporterName = "support-" + suffix;
        User user = users.save(new User(0, username, "Nama", "hash", null, Role.USER));
        User supporter = users.save(new User(0, supporterName, "Pendamping", "hash", null,
                Role.PENDAMPING));
        assertTrue(users.findByUsername(username).isPresent());
        assertTrue(users.findAll().stream().anyMatch(item -> item.getId() == user.getId()));
        assertTrue(users.findById(-1).isEmpty());
        User updatedUser = new User(user.getId(), username, "Nama baru", "hash", null, Role.USER);
        assertEquals(updatedUser, users.save(updatedUser));
        assertEquals("Nama baru", users.findById(user.getId()).orElseThrow().getName());
        assertThrows(EntityNotFoundException.class, () -> users.save(
                new User(Integer.MAX_VALUE, username, "Nama", "hash", null, Role.USER)));

        RiwayatPeriksa savedHistory = history.save(new RiwayatPeriksa(
                username, JenisInput.PESAN_TEKS, "pesan", 0.1, TingkatRisiko.AMAN,
                List.of(), "aman"));
        assertTrue(history.findById(savedHistory.getId()).isPresent());
        assertTrue(history.findById(-1L).isEmpty());
        assertFalse(history.deleteForUser(savedHistory.getId(), "pengguna-lain"));
        assertTrue(history.deleteForUser(savedHistory.getId(), username));
        assertTrue(history.findForUser(username).isEmpty());
        assertThrows(EntityNotFoundException.class, () -> history.deleteById(savedHistory.getId()));

        PolaPenipuan pattern = patterns.save(new PolaPenipuan(
                JenisPenipuan.PHISHING, "kata-" + suffix, "deskripsi"));
        assertTrue(patterns.findById(pattern.getId()).isPresent());
        assertTrue(patterns.findAll().stream().anyMatch(item -> item.getId().equals(pattern.getId())));
        PolaPenipuan changedPattern = PolaPenipuan.fromPersistence(
                pattern.getId(), pattern.getJenisPenipuan(), pattern.getKataKunci(),
                "deskripsi baru", false, pattern.getDibuatPada());
        patterns.save(changedPattern);
        assertFalse(patterns.findAktif().stream()
                .anyMatch(item -> item.getId().equals(pattern.getId())));
        patterns.deleteById(pattern.getId());
        assertThrows(EntityNotFoundException.class, () -> patterns.deleteById(pattern.getId()));
        assertThrows(EntityNotFoundException.class, () -> patterns.save(
                PolaPenipuan.fromPersistence(999_999L, JenisPenipuan.PHISHING,
                        "pola-tidak-ada-" + suffix, "deskripsi", true, Instant.now())));

        Notifikasi notification = notifications.save(new Notifikasi(
                username, "Judul", "Pesan", null));
        assertTrue(notifications.findById(notification.getId()).isPresent());
        assertTrue(notifications.findAll().stream()
                .anyMatch(item -> item.getId().equals(notification.getId())));
        assertEquals(1, notifications.findUntukPengguna(username).size());
        assertTrue(notifications.findForUser(notification.getId(), "pengguna-lain").isEmpty());
        notification.tandaiDibaca();
        notifications.save(notification);
        assertTrue(notifications.findForUser(notification.getId(), username)
                .orElseThrow().isDibaca());
        notifications.deleteById(notification.getId());
        assertThrows(EntityNotFoundException.class, () -> notifications.deleteById(notification.getId()));
        assertThrows(EntityNotFoundException.class, () -> notifications.save(
                Notifikasi.fromPersistence(999_999L, username, "Judul", "Pesan", null,
                        false, Instant.now())));

        RelasiKeluarga relation = relations.save(new RelasiKeluarga(username, supporterName));
        assertTrue(relations.findById(relation.getId()).isPresent());
        assertTrue(relations.findAll().stream().anyMatch(item -> item.getId().equals(relation.getId())));
        assertEquals(1, relations.findByPengguna(username).size());
        assertEquals(1, relations.findByPendampingAndStatus(
                supporterName, StatusPendamping.MENUNGGU).size());
        assertEquals(0, relations.findAktifByPengguna(username).size());
        assertTrue(relations.findByIdAndPendamping(relation.getId(), "salah").isEmpty());
        assertTrue(relations.findByPenggunaAndPendamping(username, "salah").isEmpty());
        assertTrue(relations.findByPenggunaAndPendamping(username, supporterName).isPresent());
        RelasiKeluarga acceptedRelation = RelasiKeluarga.fromPersistence(
                relation.getId(), username, supporterName, StatusPendamping.AKTIF,
                relation.getDibuatPada());
        relations.save(acceptedRelation);
        assertEquals(1, relations.findAktifByPengguna(username).size());
        relations.deleteById(relation.getId());
        assertThrows(EntityNotFoundException.class, () -> relations.deleteById(relation.getId()));
        assertThrows(EntityNotFoundException.class, () -> relations.save(
                RelasiKeluarga.fromPersistence(999_999L, username, supporterName,
                        StatusPendamping.AKTIF, Instant.now())));

        KartuEdukasi card = educationCards.save(new KartuEdukasi(
                JenisPenipuan.PHISHING, "judul-" + suffix, "isi"));
        assertTrue(educationCards.findById(card.getId()).isPresent());
        assertTrue(educationCards.findAll().stream().anyMatch(item -> item.getId().equals(card.getId())));
        educationCards.save(KartuEdukasi.fromPersistence(
                card.getId(), card.getJenisPenipuan(), card.getJudul(), card.getIsi(), false));
        assertFalse(educationCards.findAktif().stream()
                .anyMatch(item -> item.getId().equals(card.getId())));
        educationCards.deleteById(card.getId());
        assertThrows(EntityNotFoundException.class, () -> educationCards.deleteById(card.getId()));
        assertThrows(EntityNotFoundException.class, () -> educationCards.save(
                KartuEdukasi.fromPersistence(999_999L, JenisPenipuan.PHISHING,
                        "tidak-ada-" + suffix, "isi", true)));

        users.deleteById(user.getId());
        users.deleteById(supporter.getId());
        assertTrue(users.findByUsername(username).isEmpty());
        assertThrows(EntityNotFoundException.class, () -> users.deleteById(user.getId()));
    }
}
