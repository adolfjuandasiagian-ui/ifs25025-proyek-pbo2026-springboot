package com.cekdulu.usecase;

import java.util.List;

import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.RingkasanPengguna;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.AuthorizationException;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IRiwayatRepository;
import com.cekdulu.domain.repository.IUserRepository;

public class AdminUseCase {
    private final IUserRepository userRepository;
    private final IRiwayatRepository riwayatRepository;

    public AdminUseCase(
            IUserRepository userRepository,
            IRiwayatRepository riwayatRepository) {
        this.userRepository = userRepository;
        this.riwayatRepository = riwayatRepository;
    }

    public List<RingkasanPengguna> pengguna(String adminUsername) {
        requireAdmin(adminUsername);
        return userRepository.findAll().stream()
                .map(user -> new RingkasanPengguna(
                        user.getId(),
                        user.getUsername(),
                        user.getName(),
                        user.getRole()))
                .toList();
    }

    public List<RiwayatPeriksa> riwayatPengguna(String adminUsername, String username) {
        requireAdmin(adminUsername);
        if (userRepository.findByUsername(username).isEmpty()) {
            throw new EntityNotFoundException("Pengguna tidak ditemukan");
        }
        return riwayatRepository.findForUser(username);
    }

    private void requireAdmin(String username) {
        User user = username == null || username.isBlank()
                ? null
                : userRepository.findByUsername(username).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Fitur ini hanya tersedia untuk admin");
        }
    }
}
