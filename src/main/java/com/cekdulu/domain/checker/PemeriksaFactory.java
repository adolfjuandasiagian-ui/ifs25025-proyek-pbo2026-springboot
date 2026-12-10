package com.cekdulu.domain.checker;

import java.util.List;

import com.cekdulu.domain.entity.ItemPeriksa;

public class PemeriksaFactory {
    private final List<Pemeriksa> pemeriksa;

    public PemeriksaFactory(List<Pemeriksa> pemeriksa) {
        this.pemeriksa = List.copyOf(pemeriksa);
    }

    public List<Pemeriksa> untuk(ItemPeriksa item) {
        return pemeriksa.stream().filter(p -> p.mendukung(item)).toList();
    }
}
