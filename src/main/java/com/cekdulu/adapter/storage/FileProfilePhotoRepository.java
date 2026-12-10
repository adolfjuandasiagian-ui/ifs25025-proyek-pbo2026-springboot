package com.cekdulu.adapter.storage;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.IProfilePhotoRepository;

public class FileProfilePhotoRepository implements IProfilePhotoRepository {
    private static final long MAX_IMAGE_PIXELS = 20_000_000L;
    private static final long MAX_STORED_BYTES = 25L * 1024 * 1024;

    private final Path directory;

    public FileProfilePhotoRepository(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    @Override
    public String save(int userId, byte[] imageBytes) throws IOException {
        if (userId <= 0) {
            throw new ValidationException("Akun pengguna tidak valid");
        }
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_UPLOAD_BYTES) {
            throw new ValidationException("Ukuran foto harus lebih dari 0 dan maksimal 5 MB");
        }

        byte[] pngBytes = normalizeImage(imageBytes);
        if (pngBytes.length > MAX_STORED_BYTES) {
            throw new ValidationException("Hasil pemrosesan foto terlalu besar; pilih gambar yang lebih kecil");
        }
        Files.createDirectories(directory);

        String storedPath = "user-" + userId + ".png";
        Path destination = resolve(storedPath);
        Path temporary = Files.createTempFile(directory, "profile-" + userId + "-", ".tmp");
        try {
            Files.write(temporary, pngBytes);
            try {
                Files.move(temporary, destination,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        return storedPath;
    }

    @Override
    public Optional<byte[]> findByPath(String storedPath) throws IOException {
        if (storedPath == null || storedPath.isBlank()) {
            return Optional.empty();
        }

        Path photoPath = resolve(storedPath);
        if (!Files.isRegularFile(photoPath)) {
            return Optional.empty();
        }
        if (Files.size(photoPath) > MAX_STORED_BYTES) {
            throw new IOException("File foto profil melebihi batas ukuran");
        }
        return Optional.of(Files.readAllBytes(photoPath));
    }

    private Path resolve(String storedPath) throws IOException {
        if (!storedPath.matches("user-[1-9][0-9]*\\.png")) {
            throw new IOException("Lokasi foto profil tidak valid");
        }
        Path resolved = directory.resolve(storedPath).normalize();
        if (!directory.equals(resolved.getParent())) {
            throw new IOException("Lokasi foto profil tidak valid");
        }
        return resolved;
    }

    private byte[] normalizeImage(byte[] imageBytes) throws IOException {
        BufferedImage image;
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(imageBytes))) {
            if (input == null) {
                throw new ValidationException("File bukan gambar PNG atau JPEG yang valid");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new ValidationException("Format foto harus PNG atau JPEG");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!format.equals("png") && !format.equals("jpeg") && !format.equals("jpg")) {
                    throw new ValidationException("Format foto harus PNG atau JPEG");
                }

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > MAX_IMAGE_PIXELS) {
                    throw new ValidationException("Resolusi foto terlalu besar");
                }
                image = reader.read(0);
                if (image == null) {
                    throw new ValidationException("File gambar tidak dapat dibaca");
                }
            } finally {
                reader.dispose();
            }
        } catch (ValidationException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new ValidationException("File gambar tidak dapat dibaca");
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, "png", output)) {
                throw new IOException("Foto gagal dikonversi ke PNG");
            }
            return output.toByteArray();
        }
    }
}
