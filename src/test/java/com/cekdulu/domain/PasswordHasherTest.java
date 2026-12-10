package com.cekdulu.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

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
        assertThrows(ValidationException.class, () -> hasher.hash(null));
    }

    @Test
    void mendukungHashSha256LamaSelamaMasaMigrasi() throws Exception {
        String legacyHash = java.util.HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest("rahasia123".getBytes(StandardCharsets.UTF_8)));

        assertTrue(hasher.needsRehash(legacyHash));
        assertTrue(hasher.matches("rahasia123", legacyHash));
        assertFalse(hasher.matches("salah", legacyHash));
        assertFalse(hasher.matches(null, legacyHash));
        assertFalse(hasher.matches("rahasia123", null));
        assertFalse(hasher.matches("rahasia123", " "));
        assertFalse(hasher.needsRehash(null));
        assertFalse(hasher.needsRehash("bukan-hash"));
        assertFalse(hasher.needsRehash(hasher.hash("rahasia123")));
    }
}
