package com.cekdulu.domain.repository;

import java.util.List;
import com.cekdulu.domain.entity.KartuEdukasi;

public interface IKartuEdukasiRepository extends IRepository<KartuEdukasi, Long> {
    List<KartuEdukasi> findAktif();
}
