package com.cekdulu.domain;

public interface PasswordHasher {
    String hash(String password);

    boolean matches(String password, String passwordHash);

    boolean needsRehash(String passwordHash);
}
