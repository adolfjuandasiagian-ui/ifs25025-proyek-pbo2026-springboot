package com.cekdulu.domain.repository;

import java.util.List;
import java.util.Optional;
import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.domain.entity.StatusPendamping;

public interface IRelasiKeluargaRepository extends IRepository<RelasiKeluarga, Long> {
    List<RelasiKeluarga> findByPengguna(String username);
    List<RelasiKeluarga> findByPendampingAndStatus(String username, StatusPendamping status);
    List<RelasiKeluarga> findAktifByPengguna(String username);
    Optional<RelasiKeluarga> findByIdAndPendamping(Long id, String username);
    Optional<RelasiKeluarga> findByPenggunaAndPendamping(String pengguna, String pendamping);
}
