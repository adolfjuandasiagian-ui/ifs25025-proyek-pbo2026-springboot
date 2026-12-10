package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.AuthorizationException;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IPolaPenipuanRepository;

class PolaUseCaseTest {
    @Test
    void adminDapatMenambahDanMenonaktifkanPola() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        users.save(new User(0, "admin", "Admin", "hash", null, Role.ADMIN));
        IPolaPenipuanRepository patterns = mock(IPolaPenipuanRepository.class);
        PolaUseCase useCase = new PolaUseCase(patterns, users);
        when(patterns.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        PolaPenipuan added = useCase.tambah(
                "admin", JenisPenipuan.PHISHING, "tautan palsu", "deskripsi");
        assertEquals("tautan palsu", added.getKataKunci());
        when(patterns.findById(3L)).thenReturn(Optional.of(added));

        useCase.hapus("admin", 3L);

        assertFalse(added.isAktif());
        verify(patterns, org.mockito.Mockito.times(2)).save(added);
    }

    @Test
    void menolakAkunYangTidakBerwenangDanPolaYangTidakAda() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        users.save(new User(0, "user", "User", "hash", null, Role.USER));
        IPolaPenipuanRepository patterns = mock(IPolaPenipuanRepository.class);
        PolaUseCase useCase = new PolaUseCase(patterns, users);

        assertThrows(ValidationException.class, () -> useCase.tambah(
                "tidak-ada", JenisPenipuan.PHISHING, "kata", "deskripsi"));
        assertThrows(AuthorizationException.class, () -> useCase.tambah(
                "user", JenisPenipuan.PHISHING, "kata", "deskripsi"));
        assertThrows(AuthorizationException.class, () -> useCase.hapus("user", 1L));
        users.save(new User(0, "admin", "Admin", "hash", null, Role.ADMIN));
        assertThrows(EntityNotFoundException.class, () -> useCase.hapus("admin", 1L));
        useCase.semuaAktif();
        verify(patterns).findAktif();
    }

    @Test
    void semuaAktifMengembalikanHasilRepository() {
        IPolaPenipuanRepository patterns = mock(IPolaPenipuanRepository.class);
        List<PolaPenipuan> active = List.of(
                new PolaPenipuan(JenisPenipuan.PHISHING, "otp", "minta kode"));
        when(patterns.findAktif()).thenReturn(active);

        assertEquals(active, new PolaUseCase(patterns, new InMemoryUserRepository()).semuaAktif());
    }
}
