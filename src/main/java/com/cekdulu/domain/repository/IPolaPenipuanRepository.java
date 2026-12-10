package com.cekdulu.domain.repository;

import java.util.List;
import com.cekdulu.domain.entity.PolaPenipuan;

public interface IPolaPenipuanRepository extends IRepository<PolaPenipuan, Long> {
    List<PolaPenipuan> findAktif();
}
