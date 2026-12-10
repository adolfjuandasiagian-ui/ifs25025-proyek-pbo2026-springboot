package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.KartuEdukasi;
import com.cekdulu.domain.repository.IKartuEdukasiRepository;

class EdukasiUseCaseTest {
    @Test
    void semuaMengembalikanKartuAktifDariRepository() {
        IKartuEdukasiRepository repository = mock(IKartuEdukasiRepository.class);
        List<KartuEdukasi> cards = List.of(
                new KartuEdukasi(JenisPenipuan.PHISHING, "Jaga OTP", "Jangan bagikan OTP."));
        when(repository.findAktif()).thenReturn(cards);

        assertEquals(cards, new EdukasiUseCase(repository).semua());
    }
}
