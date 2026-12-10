package com.cekdulu.domain.repository;

import java.util.List;

import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.entity.ItemPeriksa;

public interface IAiAnalyzer {
    HasilPemeriksaan periksa(ItemPeriksa item);

    String jelaskan(double score, String risk, List<String> indicators, String mode);
}
