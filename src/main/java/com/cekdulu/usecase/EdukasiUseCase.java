package com.cekdulu.usecase;

import java.util.List;

import com.cekdulu.domain.entity.KartuEdukasi;
import com.cekdulu.domain.repository.IKartuEdukasiRepository;

public class EdukasiUseCase {
    private final IKartuEdukasiRepository kartuRepository;

    public EdukasiUseCase(IKartuEdukasiRepository kartuRepository) {
        this.kartuRepository = kartuRepository;
    }

    public List<KartuEdukasi> semua() {
        return kartuRepository.findAktif();
    }
}
