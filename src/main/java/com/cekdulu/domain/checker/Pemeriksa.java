package com.cekdulu.domain.checker;

public interface Pemeriksa {
    boolean mendukung(com.cekdulu.domain.entity.ItemPeriksa item);

    HasilPemeriksaan periksa(com.cekdulu.domain.entity.ItemPeriksa item);
}
