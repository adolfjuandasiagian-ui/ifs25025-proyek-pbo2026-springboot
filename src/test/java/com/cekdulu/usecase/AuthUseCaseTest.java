package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.adapter.security.BcryptPasswordHasher;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.ValidationException;

class AuthUseCaseTest {
    private AuthUseCase authUseCase;

    @BeforeEach
    void setUp() {
        authUseCase = new AuthUseCase(new InMemoryUserRepository(), new BcryptPasswordHasher());
    }

    @Test
    void daftarLaluLoginBerhasil() {
        User dibuat = authUseCase.register("budi", "Budi", "sandi12345");
        assertTrue(dibuat.getId() > 0);
        assertEquals(Role.USER, dibuat.getRole());

        User masuk = authUseCase.login("budi", "sandi12345");
        assertEquals(dibuat.getId(), masuk.getId());
    }

    @Test
    void usernameGandaDitolak() {
        authUseCase.register("budi", "Budi", "sandi12345");
        assertThrows(ValidationException.class,
                () -> authUseCase.register("budi", "Budi Lain", "sandi67890"));
    }

    @Test
    void passwordPendekDitolak() {
        assertThrows(ValidationException.class,
                () -> authUseCase.register("ani", "Ani", "pendek"));
    }

    @Test
    void loginDenganPasswordSalahDitolak() {
        authUseCase.register("budi", "Budi", "sandi12345");
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", "salah-salah"));
    }

    @Test
    void loginUsernameTidakAdaDitolak() {
        assertThrows(ValidationException.class, () -> authUseCase.login("tidakada", "sandi12345"));
    }
}
