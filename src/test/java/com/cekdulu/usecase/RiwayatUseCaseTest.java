package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IRiwayatRepository;

class RiwayatUseCaseTest {
    @Test
    void mengembalikanDanMenghapusRiwayatPengguna() {
        IRiwayatRepository repository = mock(IRiwayatRepository.class);
        RiwayatUseCase useCase = new RiwayatUseCase(repository);
        List<RiwayatPeriksa> histories = List.of();
        when(repository.findForUser("sari")).thenReturn(histories);
        when(repository.deleteForUser(3L, "sari")).thenReturn(true);

        assertEquals(histories, useCase.milik("sari"));
        useCase.hapus("sari", 3L);

        verify(repository).deleteForUser(3L, "sari");
    }

    @Test
    void menghapusRiwayatYangTidakDimilikiMelemparNotFound() {
        IRiwayatRepository repository = mock(IRiwayatRepository.class);
        when(repository.deleteForUser(3L, "sari")).thenReturn(false);

        assertThrows(EntityNotFoundException.class,
                () -> new RiwayatUseCase(repository).hapus("sari", 3L));
    }
}
