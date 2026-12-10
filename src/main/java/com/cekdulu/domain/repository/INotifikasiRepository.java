package com.cekdulu.domain.repository;

import java.util.List;
import java.util.Optional;
import com.cekdulu.domain.entity.Notifikasi;

public interface INotifikasiRepository extends IRepository<Notifikasi, Long> {
    List<Notifikasi> findUntukPengguna(String username);
    Optional<Notifikasi> findForUser(Long id, String username);
}
