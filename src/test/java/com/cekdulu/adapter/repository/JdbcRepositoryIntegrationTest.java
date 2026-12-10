package com.cekdulu.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        User supporter = users.save(new User(
                0, supporterName, "Pendamping", "hash", null, Role.PENDAMPING));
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
        assertEquals(1, history.findAll().size());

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
}
