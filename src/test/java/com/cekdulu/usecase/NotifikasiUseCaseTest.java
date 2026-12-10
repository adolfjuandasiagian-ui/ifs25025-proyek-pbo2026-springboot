package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.INotifikasiRepository;

class NotifikasiUseCaseTest {
    @Test
    void mengembalikanNotifikasiDanMenandaiYangDimilikiPengguna() {
        INotifikasiRepository repository = mock(INotifikasiRepository.class);
        NotifikasiUseCase useCase = new NotifikasiUseCase(repository);
        Notifikasi notification = new Notifikasi("sari", "Info", "Pesan", null);
        when(repository.findUntukPengguna("sari")).thenReturn(List.of(notification));
        when(repository.findForUser(1L, "sari")).thenReturn(Optional.of(notification));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(List.of(notification), useCase.untukPengguna("sari"));
        useCase.tandaiDibaca("sari", 1L);

        assertTrue(notification.isDibaca());
        verify(repository).save(notification);
    }

    @Test
    void menolakNotifikasiMilikPenggunaLainAtauYangTidakAda() {
        INotifikasiRepository repository = mock(INotifikasiRepository.class);
        NotifikasiUseCase useCase = new NotifikasiUseCase(repository);
        Notifikasi notification = new Notifikasi("sari", "Info", "Pesan", null);
        when(repository.findForUser(1L, "andi")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.tandaiDibaca("andi", 1L));
        assertFalse(notification.isDibaca());
    }
}
