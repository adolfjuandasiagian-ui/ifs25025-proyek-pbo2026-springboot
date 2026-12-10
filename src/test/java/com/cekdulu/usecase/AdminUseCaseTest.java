package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.AuthorizationException;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IRiwayatRepository;

class AdminUseCaseTest {
    @Test
    void adminDapatMelihatDaftarPenggunaTanpaHashPassword() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User admin = users.save(new User(0, "admin", "Admin", "secret-hash", null, Role.ADMIN));
        users.save(new User(0, "sari", "Sari", "user-hash", null, Role.USER));
        AdminUseCase useCase = new AdminUseCase(users, mock(IRiwayatRepository.class));

        var summaries = useCase.pengguna(admin.getUsername());

        assertEquals(2, summaries.size());
        assertEquals("sari", summaries.get(1).username());
    }

    @Test
    void hanyaAdminDapatMelihatRiwayatPenggunaLain() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User user = users.save(new User(0, "sari", "Sari", "hash", null, Role.USER));
        IRiwayatRepository histories = mock(IRiwayatRepository.class);
        when(histories.findForUser(user.getUsername())).thenReturn(List.of());
        AdminUseCase useCase = new AdminUseCase(users, histories);

        assertThrows(AuthorizationException.class,
                () -> useCase.pengguna(user.getUsername()));
        assertThrows(AuthorizationException.class,
                () -> useCase.riwayatPengguna(user.getUsername(), user.getUsername()));
    }

    @Test
    void adminMelihatRiwayatHanyaUntukPenggunaYangTerdaftar() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User admin = users.save(new User(0, "admin", "Admin", "hash", null, Role.ADMIN));
        AdminUseCase useCase = new AdminUseCase(users, mock(IRiwayatRepository.class));

        assertThrows(EntityNotFoundException.class,
                () -> useCase.riwayatPengguna(admin.getUsername(), "tidak-ada"));
    }
}
