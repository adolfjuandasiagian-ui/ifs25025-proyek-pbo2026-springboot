package com.cekdulu.usecase;

import java.util.List;

import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.AuthorizationException;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IPolaPenipuanRepository;
import com.cekdulu.domain.repository.IUserRepository;

public class PolaUseCase {
    private final IPolaPenipuanRepository polaRepository;
    private final IUserRepository userRepository;

    public PolaUseCase(IPolaPenipuanRepository polaRepository, IUserRepository userRepository) {
        this.polaRepository = polaRepository;
        this.userRepository = userRepository;
    }

    public List<PolaPenipuan> semuaAktif() {
        return polaRepository.findAktif();
    }

    public PolaPenipuan tambah(String admin, JenisPenipuan jenis, String kataKunci, String deskripsi) {
        requireAdmin(admin);
        return polaRepository.save(new PolaPenipuan(jenis, kataKunci, deskripsi));
    }

    public void hapus(String admin, Long id) {
        requireAdmin(admin);
        PolaPenipuan pola = polaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pola tidak ditemukan"));
        pola.nonaktifkan();
        polaRepository.save(pola);
    }

    private void requireAdmin(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Akun tidak ditemukan"));
        if (user.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Fitur ini hanya tersedia untuk admin");
        }
    }
}
