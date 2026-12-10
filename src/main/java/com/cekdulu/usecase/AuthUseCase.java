package com.cekdulu.usecase;

import com.cekdulu.domain.PasswordHasher;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IUserRepository;

public class AuthUseCase {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final IUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AuthUseCase(IUserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public User register(String username, String name, String password) {
        return register(username, name, password, Role.USER);
    }

    public User register(String username, String name, String password, Role role) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username tidak boleh kosong");
        }
        if (name == null || name.isBlank()) {
            throw new ValidationException("Nama tidak boleh kosong");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD_LENGTH + " karakter");
        }
        if (role != Role.USER && role != Role.PENDAMPING) {
            throw new ValidationException("Role pendaftaran tidak valid");
        }
        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new ValidationException("Username sudah digunakan");
        }

        User user = new User(0, username.trim(), name.trim(),
                passwordHasher.hash(password), null, role);
        return userRepository.save(user);
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new ValidationException("Username dan password wajib diisi");
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new ValidationException("Username atau password salah"));

        if (!passwordHasher.matches(password, user.getPasswordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        if (passwordHasher.needsRehash(user.getPasswordHash())) {
            user = userRepository.save(new User(
                    user.getId(),
                    user.getUsername(),
                    user.getName(),
                    passwordHasher.hash(password),
                    user.getProfilePhotoPath(),
                    user.getRole()));
        }
        return user;
    }
}
