package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.adapter.security.BcryptPasswordHasher;
import com.cekdulu.domain.PasswordHasher;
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

    @Test
    void pendaftaranMemvalidasiUsernameNamaPasswordDanRole() {
        assertThrows(ValidationException.class,
                () -> authUseCase.register(null, "Nama", "sandi12345"));
        assertThrows(ValidationException.class,
                () -> authUseCase.register(" ", "Nama", "sandi12345"));
        assertThrows(ValidationException.class,
                () -> authUseCase.register("nama", null, "sandi12345"));
        assertThrows(ValidationException.class,
                () -> authUseCase.register("nama", " ", "sandi12345"));
        assertThrows(ValidationException.class,
                () -> authUseCase.register("nama", "Nama", null));
        assertThrows(ValidationException.class,
                () -> authUseCase.register("nama", "Nama", "sandi12345", Role.ADMIN));
    }

    @Test
    void loginMemvalidasiInputDanMenyimpanUlangHashYangPerluDiperbarui() {
        assertThrows(ValidationException.class, () -> authUseCase.login(null, "password"));
        assertThrows(ValidationException.class, () -> authUseCase.login(" ", "password"));
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", null));
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", " "));

        InMemoryUserRepository users = new InMemoryUserRepository();
        User original = users.save(new User(0, "rehash", "Nama", "old-hash", null, Role.USER));
        PasswordHasher hasher = new PasswordHasher() {
            @Override
            public String hash(String password) {
                return "new-" + password;
            }

            @Override
            public boolean matches(String password, String passwordHash) {
                return "password".equals(password) && "old-hash".equals(passwordHash);
            }

            @Override
            public boolean needsRehash(String passwordHash) {
                return true;
            }
        };

        User loggedIn = new AuthUseCase(users, hasher).login("rehash", "password");

        assertEquals(original.getId(), loggedIn.getId());
        assertEquals("new-password", users.findById(original.getId()).orElseThrow().getPasswordHash());
    }
}
