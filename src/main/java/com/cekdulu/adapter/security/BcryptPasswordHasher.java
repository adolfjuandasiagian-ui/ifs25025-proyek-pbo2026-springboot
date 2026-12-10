package com.cekdulu.adapter.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.cekdulu.domain.PasswordHasher;
import com.cekdulu.domain.exception.ValidationException;

public final class BcryptPasswordHasher implements PasswordHasher {
    private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

    @Override
    public String hash(String password) {
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password tidak boleh kosong");
        }
        return BCRYPT.encode(password);
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        if (password == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        if (needsRehash(passwordHash)) {
            byte[] candidateHash = legacyHash(password).getBytes(StandardCharsets.US_ASCII);
            byte[] storedHash = passwordHash.getBytes(StandardCharsets.US_ASCII);
            return MessageDigest.isEqual(candidateHash, storedHash);
        }
        return BCRYPT.matches(password, passwordHash);
    }

    @Override
    public boolean needsRehash(String passwordHash) {
        return passwordHash != null && passwordHash.matches("[a-fA-F0-9]{64}");
    }

    private String legacyHash(String password) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(password.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 tidak tersedia", exception);
        }
    }
}
