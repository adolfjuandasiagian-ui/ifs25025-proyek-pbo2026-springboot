package com.cekdulu.framework.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.cekdulu.domain.entity.JenisPenipuan;

public record PolaRequest(
        @NotNull JenisPenipuan jenisPenipuan,
        @NotBlank @Size(max = 200) String kataKunci,
        @NotBlank @Size(max = 500) String deskripsi) {
}
