package com.cekdulu.usecase;

import java.util.List;

import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IRiwayatRepository;

public class RiwayatUseCase {
    private final IRiwayatRepository riwayatRepository;

    public RiwayatUseCase(IRiwayatRepository riwayatRepository) {
        this.riwayatRepository = riwayatRepository;
    }

    public List<RiwayatPeriksa> milik(String username) {
        return riwayatRepository.findForUser(username);
    }

    public void hapus(String username, Long id) {
        if (!riwayatRepository.deleteForUser(id, username)) {
            throw new EntityNotFoundException("Riwayat tidak ditemukan");
        }
    }
}
