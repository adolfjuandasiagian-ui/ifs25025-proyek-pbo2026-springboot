package com.cekdulu.domain.repository;

import java.util.List;

import com.cekdulu.domain.entity.RiwayatPeriksa;

public interface IRiwayatRepository extends IRepository<RiwayatPeriksa, Long> {
    List<RiwayatPeriksa> findForUser(String username);

    boolean deleteForUser(Long id, String username);
}
