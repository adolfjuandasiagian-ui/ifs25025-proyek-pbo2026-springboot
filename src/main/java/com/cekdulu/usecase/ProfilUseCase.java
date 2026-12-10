package com.cekdulu.usecase;

import java.io.IOException;
import java.util.Optional;

import com.cekdulu.domain.PasswordHasher;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IProfilePhotoRepository;
import com.cekdulu.domain.repository.IUserRepository;

public class ProfilUseCase {
    private final IUserRepository userRepository;
    private final IProfilePhotoRepository profilePhotoRepository;
    private final PasswordHasher passwordHasher;

    public ProfilUseCase(
            IUserRepository userRepository,
            IProfilePhotoRepository profilePhotoRepository,
            PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.profilePhotoRepository = profilePhotoRepository;
        this.passwordHasher = passwordHasher;
    }

    public User updateAccount(int userId, String name, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan"));
        if (name == null || name.isBlank()) {
            throw new ValidationException("Nama tidak boleh kosong");
        }
        if (newPassword != null && !newPassword.isBlank() && newPassword.length() < 8) {
            throw new ValidationException("Password minimal 8 karakter");
        }
        String passwordHash = newPassword == null || newPassword.isBlank()
                ? user.getPasswordHash()
                : passwordHasher.hash(newPassword);
        return userRepository.save(new User(
                user.getId(),
                user.getUsername(),
                name.trim(),
                passwordHash,
                user.getProfilePhotoPath(),
                user.getRole()));
    }

    public User updateProfilePhoto(int userId, byte[] imageBytes) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan"));
        String photoPath = profilePhotoRepository.save(userId, imageBytes);
        User updatedUser = new User(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getPasswordHash(),
                photoPath,
                user.getRole());
        return userRepository.save(updatedUser);
    }

    public Optional<byte[]> profilePhoto(User user) throws IOException {
        if (user == null) {
            throw new IllegalArgumentException("Pengguna tidak boleh kosong");
        }
        return profilePhotoRepository.findByPath(user.getProfilePhotoPath());
    }
}
