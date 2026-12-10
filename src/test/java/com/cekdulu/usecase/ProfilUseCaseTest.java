package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.adapter.security.BcryptPasswordHasher;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IProfilePhotoRepository;

class ProfilUseCaseTest {
    @Test
    void memperbaruiFotoTanpaMengubahDataAkunLain() throws Exception {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User user = users.save(new User(0, "sari", "Sari", "hash", null, Role.USER));
        IProfilePhotoRepository photos = new IProfilePhotoRepository() {
            @Override
            public String save(int userId, byte[] imageBytes) {
                return "user-" + userId + ".png";
            }

            @Override
            public Optional<byte[]> findByPath(String storedPath) {
                return Optional.empty();
            }
        };
        ProfilUseCase useCase = new ProfilUseCase(users, photos, new BcryptPasswordHasher());

        User updated = useCase.updateProfilePhoto(user.getId(), new byte[] {1});

        assertEquals("user-" + user.getId() + ".png", updated.getProfilePhotoPath());
        assertEquals("sari", updated.getUsername());
        assertEquals("Sari", updated.getName());
        assertEquals(Role.USER, updated.getRole());
    }

    @Test
    void memperbaruiNamaDanPasswordOpsional() throws Exception {
        InMemoryUserRepository users = new InMemoryUserRepository();
        BcryptPasswordHasher hasher = new BcryptPasswordHasher();
        User user = users.save(new User(
                0, "sari", "Sari", hasher.hash("password-lama"), null, Role.USER));
        IProfilePhotoRepository photos = new EmptyProfilePhotoRepository();
        ProfilUseCase useCase = new ProfilUseCase(users, photos, hasher);

        User updated = useCase.updateAccount(user.getId(), " Sari Baru ", "password-baru");

        assertEquals("Sari Baru", updated.getName());
        assertTrue(hasher.matches("password-baru", updated.getPasswordHash()));
        assertEquals(user.getRole(), updated.getRole());
    }

    @Test
    void menolakNamaKosongDanPasswordPendek() throws Exception {
        InMemoryUserRepository users = new InMemoryUserRepository();
        BcryptPasswordHasher hasher = new BcryptPasswordHasher();
        User user = users.save(new User(
                0, "sari", "Sari", hasher.hash("password-lama"), null, Role.USER));
        ProfilUseCase useCase = new ProfilUseCase(users, new EmptyProfilePhotoRepository(), hasher);

        assertThrows(ValidationException.class,
                () -> useCase.updateAccount(user.getId(), " ", ""));
        assertThrows(ValidationException.class,
                () -> useCase.updateAccount(user.getId(), "Sari", "pendek"));
    }

    @Test
    void mempertahankanPasswordUntukInputOpsionalKosongDanMencariFoto() throws Exception {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User user = users.save(new User(0, "sari", "Sari", "existing-hash", null, Role.USER));
        IProfilePhotoRepository photos = new EmptyProfilePhotoRepository();
        ProfilUseCase useCase = new ProfilUseCase(users, photos, new BcryptPasswordHasher());

        User unchangedPassword = useCase.updateAccount(user.getId(), "Sari", null);
        User blankPassword = useCase.updateAccount(user.getId(), "Sari", " ");

        assertEquals("existing-hash", unchangedPassword.getPasswordHash());
        assertEquals("existing-hash", blankPassword.getPasswordHash());
        assertTrue(useCase.profilePhoto(blankPassword).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> useCase.profilePhoto(null));
        assertThrows(EntityNotFoundException.class,
                () -> useCase.updateAccount(999, "Sari", null));
        assertThrows(EntityNotFoundException.class,
                () -> useCase.updateProfilePhoto(999, new byte[] {1}));
    }

    private static class EmptyProfilePhotoRepository implements IProfilePhotoRepository {
        @Override
        public String save(int userId, byte[] imageBytes) {
            return "user-" + userId + ".png";
        }

        @Override
        public Optional<byte[]> findByPath(String storedPath) {
            return Optional.empty();
        }
    }
}
