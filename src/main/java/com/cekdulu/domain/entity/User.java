package com.cekdulu.domain.entity;

import com.cekdulu.domain.exception.ValidationException;

public class User {
    private int id;

    private String username;

    private String name;

    private String passwordHash;

    private String profilePhotoPath;

    private Role role;

    public User(
            int id,
            String username,
            String name,
            String passwordHash,
            String profilePhotoPath,
            Role role) {
        if (id < 0) {
            throw new ValidationException("ID pengguna tidak valid");
        }
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username tidak boleh kosong");
        }
        if (name == null || name.isBlank()) {
            throw new ValidationException("Nama tidak boleh kosong");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("Password tidak boleh kosong");
        }
        if (role == null) {
            throw new ValidationException("Role pengguna tidak boleh kosong");
        }

        this.id = id;
        this.username = username.trim();
        this.name = name.trim();
        this.passwordHash = passwordHash;
        this.profilePhotoPath = profilePhotoPath == null || profilePhotoPath.isBlank()
                ? null
                : profilePhotoPath.trim();
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getProfilePhotoPath() {
        return profilePhotoPath;
    }

    public Role getRole() {
        return role;
    }

}