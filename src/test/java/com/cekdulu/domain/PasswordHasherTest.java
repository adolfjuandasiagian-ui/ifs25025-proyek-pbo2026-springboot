package com.cekdulu.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.security.BcryptPasswordHasher;
import com.cekdulu.domain.exception.ValidationException;

class PasswordHasherTest {
    private final PasswordHasher hasher = new BcryptPasswordHasher();

    @Test
    void hashMenggunakanSaltDanTetapDapatDiverifikasi() {
        String pertama = hasher.hash("rahasia123");
        String kedua = hasher.hash("rahasia123");

        assertNotEquals(pertama, kedua);
        assertTrue(hasher.matches("rahasia123", pertama));
    }

    @Test
    void matchesBenarDanSalah() {
        String hash = hasher.hash("rahasia123");
        assertTrue(hasher.matches("rahasia123", hash));
        assertFalse(hasher.matches("salah", hash));
    }

    @Test
    void passwordKosongDitolak() {
        assertThrows(ValidationException.class, () -> hasher.hash(" "));
    }
}
