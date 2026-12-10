package com.cekdulu.framework.api;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.usecase.KeluargaUseCase;

@RestController
@RequestMapping("/api/v1/keluarga")
public class KeluargaController {
    private final KeluargaUseCase keluargaUseCase;

    public KeluargaController(KeluargaUseCase keluargaUseCase) {
        this.keluargaUseCase = keluargaUseCase;
    }

    @GetMapping
    public List<RelasiKeluarga> relasi(Principal principal) {
        return keluargaUseCase.relasiMilik(principal.getName());
    }

    @GetMapping("/permintaan")
    public List<RelasiKeluarga> permintaan(Principal principal) {
        return keluargaUseCase.permintaanMasuk(principal.getName());
    }

    @PostMapping
    public RelasiKeluarga minta(
            @Valid @RequestBody RelasiRequest request, Principal principal) {
        return keluargaUseCase.mintaPendamping(principal.getName(), request.usernamePendamping());
    }

    @PostMapping("/{id}/putusan")
    public RelasiKeluarga putuskan(
            @PathVariable Long id,
            @Valid @RequestBody PutusanRelasiRequest request,
            Principal principal) {
        return keluargaUseCase.putuskan(principal.getName(), id, request.diterima());
    }
}
