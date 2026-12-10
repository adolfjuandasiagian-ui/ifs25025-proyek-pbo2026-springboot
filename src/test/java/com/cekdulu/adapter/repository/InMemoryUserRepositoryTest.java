package com.cekdulu.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;

class InMemoryUserRepositoryTest {
    @Test
    void menyimpanMencariMemperbaruiDanMenghapusPengguna() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        User created = repository.save(new User(0, " sari ", " Sari ", "hash", null, Role.USER));

        assertEquals(1, created.getId());
        assertTrue(repository.findById(created.getId()).isPresent());
        assertTrue(repository.findByUsername("sari").isPresent());

        User updated = repository.save(new User(
                created.getId(), "sari", "Sari Baru", "hash-baru", " photo.png ", Role.PENDAMPING));
        assertEquals("Sari Baru", repository.findByUsername("sari").orElseThrow().getName());
        assertEquals(1, repository.findAll().size());

        repository.deleteById(updated.getId());
        assertTrue(repository.findById(updated.getId()).isEmpty());
        assertTrue(repository.findByUsername("sari").isEmpty());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void menolakIdYangTidakAdaDanUsernameDuplikat() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        repository.save(new User(0, "sari", "Sari", "hash", null, Role.USER));
        repository.save(new User(0, "budi", "Budi", "hash", null, Role.USER));
        User third = repository.save(new User(0, "andi", "Andi", "hash", null, Role.USER));

        assertThrows(EntityNotFoundException.class, () -> repository.save(
                new User(50, "hilang", "Hilang", "hash", null, Role.USER)));
        assertThrows(ValidationException.class, () -> repository.save(
                new User(0, "sari", "Duplikat", "hash", null, Role.USER)));
        assertThrows(ValidationException.class, () -> repository.save(
                new User(third.getId(), "budi", "Duplikat", "hash", null, Role.USER)));
        assertThrows(EntityNotFoundException.class, () -> repository.deleteById(99));
    }
}
