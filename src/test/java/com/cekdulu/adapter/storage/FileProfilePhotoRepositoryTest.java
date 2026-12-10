package com.cekdulu.adapter.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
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

    private byte[] imageBytes(String format) throws IOException {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, format, output);
            return output.toByteArray();
        }
    }
}
