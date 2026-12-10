package com.cekdulu.usecase;

import java.util.List;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.INotifikasiRepository;

public class NotifikasiUseCase {
    private final INotifikasiRepository notifikasiRepository;

    public NotifikasiUseCase(INotifikasiRepository notifikasiRepository) {
        this.notifikasiRepository = notifikasiRepository;
    }

    public List<Notifikasi> untukPengguna(String username) {
        return notifikasiRepository.findUntukPengguna(username);
    }

    public void tandaiDibaca(String username, Long id) {
        Notifikasi notifikasi = notifikasiRepository.findForUser(id, username)
                .orElseThrow(() -> new EntityNotFoundException("Notifikasi tidak ditemukan"));
        notifikasi.tandaiDibaca();
        notifikasiRepository.save(notifikasi);
    }
}
