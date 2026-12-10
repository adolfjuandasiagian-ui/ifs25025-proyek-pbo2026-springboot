package com.cekdulu.adapter.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IProfilePhotoRepository;

class FileProfilePhotoRepositoryTest {
    @TempDir
    Path tempDirectory;

    private FileProfilePhotoRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileProfilePhotoRepository(tempDirectory);
    }

    @Test
    void menyimpanDanMembacaFotoSebagaiPng() throws IOException {
        String path = repository.save(12, imageBytes("jpeg"));

        assertEquals("user-12.png", path);
        byte[] storedPhoto = repository.findByPath(path).orElseThrow();
        BufferedImage decoded = ImageIO.read(new java.io.ByteArrayInputStream(storedPhoto));
        assertNotNull(decoded);
        assertEquals(4, decoded.getWidth());
        assertEquals(4, decoded.getHeight());
    }

    @Test
    void menolakFileYangBukanGambar() {
        assertThrows(ValidationException.class,
                () -> repository.save(12, new byte[] {1, 2, 3}));
    }

    @Test
    void menolakFotoYangMelebihiBatasUnggah() {
        assertThrows(ValidationException.class,
                () -> repository.save(12, new byte[IProfilePhotoRepository.MAX_UPLOAD_BYTES + 1]));
    }

    @Test
    void memvalidasiAkunDanIsiUnggahan() {
        assertThrows(ValidationException.class, () -> repository.save(0, imageBytes("png")));
        assertThrows(ValidationException.class, () -> repository.save(-1, imageBytes("png")));
        assertThrows(ValidationException.class, () -> repository.save(12, null));
        assertThrows(ValidationException.class, () -> repository.save(12, new byte[0]));
    }

    @Test
    void menolakFormatGambarYangTidakDidukung() throws IOException {
        assertThrows(ValidationException.class, () -> repository.save(12, imageBytes("gif")));
    }

    @Test
    void pathKosongTidakAdaDanTidakValidDitanganiDenganAman() throws IOException {
        assertTrue(repository.findByPath(null).isEmpty());
        assertTrue(repository.findByPath(" ").isEmpty());
        assertTrue(repository.findByPath("user-12.png").isEmpty());
        assertThrows(IOException.class, () -> repository.findByPath("../user-12.png"));
        assertThrows(IOException.class, () -> repository.findByPath("other.png"));
    }

    @Test
    void fileTersimpanYangMelebihiBatasDitolak() throws IOException {
        Files.write(tempDirectory.resolve("user-12.png"), new byte[25 * 1024 * 1024 + 1]);

        assertThrows(IOException.class, () -> repository.findByPath("user-12.png"));
    }

    @Test
    void menyimpanUlangFotoMenggantiFileLama() throws IOException {
        String path = repository.save(12, imageBytes("png"));
        byte[] replacement = imageBytes("jpeg");

        assertEquals(path, repository.save(12, replacement));
        assertNotNull(repository.findByPath(path).orElseThrow());
    }

    private byte[] imageBytes(String format) throws IOException {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, format, output);
            return output.toByteArray();
        }
    }
}
