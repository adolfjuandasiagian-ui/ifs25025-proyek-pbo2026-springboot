package com.cekdulu.usecase;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.StatusPendamping;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.INotifikasiRepository;
import com.cekdulu.domain.repository.IRelasiKeluargaRepository;
import com.cekdulu.domain.repository.IUserRepository;

public class KeluargaUseCase {
    private final IRelasiKeluargaRepository relasiRepository;
    private final IUserRepository userRepository;
    private final INotifikasiRepository notifikasiRepository;

    public KeluargaUseCase(
            IRelasiKeluargaRepository relasiRepository,
            IUserRepository userRepository,
            INotifikasiRepository notifikasiRepository) {
        this.relasiRepository = relasiRepository;
        this.userRepository = userRepository;
        this.notifikasiRepository = notifikasiRepository;
    }

    @Transactional
    public RelasiKeluarga mintaPendamping(String pengguna, String usernamePendamping) {
        User pemilik = cariPengguna(pengguna);
        User pendamping = cariPengguna(usernamePendamping);
        if (pemilik.getUsername().equalsIgnoreCase(pendamping.getUsername())) {
            throw new ValidationException("Akun tidak dapat menjadi pendamping bagi dirinya sendiri");
        }
        if (pendamping.getRole() != Role.PENDAMPING) {
            throw new ValidationException("Akun tujuan belum terdaftar sebagai pendamping");
        }
        if (relasiRepository.findByPenggunaAndPendamping(
                pemilik.getUsername(), pendamping.getUsername()).isPresent()) {
            throw new ValidationException("Permintaan pendampingan sudah pernah dibuat");
        }
        RelasiKeluarga relasi = relasiRepository.save(
                new RelasiKeluarga(pemilik.getUsername(), pendamping.getUsername()));
        notifikasiRepository.save(new Notifikasi(
                pendamping.getUsername(),
                "Permintaan pendampingan baru",
                pemilik.getName() + " meminta Anda menjadi pendamping.",
                "keluarga"));
        return relasi;
    }

    public List<RelasiKeluarga> relasiMilik(String username) {
        return relasiRepository.findByPengguna(username);
    }

    public List<RelasiKeluarga> permintaanMasuk(String username) {
        return relasiRepository.findByPendampingAndStatus(username, StatusPendamping.MENUNGGU);
    }

    public List<RelasiKeluarga> penggunaYangDidampingi(String username) {
        return relasiRepository.findByPendampingAndStatus(username, StatusPendamping.AKTIF);
    }

    @Transactional
    public RelasiKeluarga putuskan(String usernamePendamping, Long relasiId, boolean diterima) {
        RelasiKeluarga relasi = relasiRepository.findByIdAndPendamping(relasiId, usernamePendamping)
                .orElseThrow(() -> new EntityNotFoundException("Permintaan pendampingan tidak ditemukan"));
        relasi.putuskan(usernamePendamping, diterima);
        relasiRepository.save(relasi);
        String pesan = diterima
                ? "Permintaan pendampingan Anda telah diterima."
                : "Permintaan pendampingan Anda ditolak.";
        notifikasiRepository.save(new Notifikasi(
                relasi.getUsernamePengguna(), "Status pendampingan", pesan, "keluarga"));
        return relasi;
    }

    private User cariPengguna(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username wajib diisi");
        }
        return userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new EntityNotFoundException("Akun tujuan tidak ditemukan"));
    }
}
