package com.cekdulu.framework.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.ModeTampilan;

public record PeriksaRequest(
        @NotNull JenisInput jenis,
        @NotBlank @Size(max = 10_000) String isi,
        @NotNull ModeTampilan mode) {
}
