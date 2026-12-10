package com.cekdulu.domain.repository;

import java.io.IOException;
import java.util.Optional;

public interface IProfilePhotoRepository {
    int MAX_UPLOAD_BYTES = 5 * 1024 * 1024;

    String save(int userId, byte[] imageBytes) throws IOException;

    Optional<byte[]> findByPath(String storedPath) throws IOException;
}
